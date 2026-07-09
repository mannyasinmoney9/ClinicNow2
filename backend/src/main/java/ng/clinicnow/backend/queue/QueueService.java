package ng.clinicnow.backend.queue;

import ng.clinicnow.backend.clinic.Clinic;
import ng.clinicnow.backend.clinic.ClinicRepository;
import ng.clinicnow.backend.queue.dto.QueueEntryResponse;
import ng.clinicnow.backend.queue.dto.QueueSnapshot;
import ng.clinicnow.backend.queue.dto.UserNotification;
import ng.clinicnow.backend.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class QueueService {

    private final QueueRepository queueRepository;
    private final ClinicRepository clinicRepository;
    private final SimpMessagingTemplate messaging;

    public QueueService(QueueRepository queueRepository,
                        ClinicRepository clinicRepository,
                        SimpMessagingTemplate messaging) {
        this.queueRepository = queueRepository;
        this.clinicRepository = clinicRepository;
        this.messaging = messaging;
    }

    @Transactional
    public QueueEntry join(Long clinicId, User user) {
        Clinic clinic = clinicRepository.findById(clinicId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Clinic not found"));

        queueRepository.findFirstByUserIdAndStatusOrderByJoinedAtDesc(user.getId(), QueueStatus.WAITING)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already in a queue");
                });

        int nextNumber = queueRepository.findFirstByClinicIdOrderByQueueNumberDesc(clinicId)
                .map(entry -> entry.getQueueNumber() + 1)
                .orElse(1);

        QueueEntry entry = new QueueEntry();
        entry.setClinicId(clinicId);
        entry.setUserId(user.getId());
        entry.setPatientName(user.getFullName());
        entry.setQueueNumber(nextNumber);
        entry.setStatus(QueueStatus.WAITING);
        queueRepository.save(entry);

        refreshClinicStats(clinic);
        broadcastSnapshot(clinicId);
        return entry;
    }

    @Transactional(readOnly = true)
    public QueueEntry myCurrent(User user) {
        return queueRepository.findFirstByUserIdAndStatusOrderByJoinedAtDesc(user.getId(), QueueStatus.WAITING)
                .or(() -> queueRepository.findFirstByUserIdAndStatusOrderByJoinedAtDesc(user.getId(), QueueStatus.CALLED))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "You are not in any queue"));
    }

    @Transactional(readOnly = true)
    public int positionOf(QueueEntry entry) {
        if (entry.getStatus() != QueueStatus.WAITING) {
            return 0;
        }
        List<QueueEntry> waiting = queueRepository
                .findByClinicIdAndStatusOrderByQueueNumberAsc(entry.getClinicId(), QueueStatus.WAITING);
        int position = 1;
        for (QueueEntry e : waiting) {
            if (e.getId().equals(entry.getId())) {
                return position;
            }
            position++;
        }
        return 0; // entry not found in WAITING list
    }

    @Transactional(readOnly = true)
    public int aheadCount(Long entryId) {
        QueueEntry entry = queueRepository.findById(entryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue entry not found"));
        int pos = positionOf(entry);
        return Math.max(0, pos - 1);
    }

    @Transactional(readOnly = true)
    public List<QueueEntry> clinicQueue(Long clinicId) {
        return queueRepository.findByClinicIdAndStatusOrderByQueueNumberAsc(clinicId, QueueStatus.WAITING);
    }

    @Transactional
    public QueueEntry updateStatus(Long entryId, QueueStatus status) {
        QueueEntry entry = queueRepository.findById(entryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue entry not found"));
        entry.setStatus(status);
        queueRepository.save(entry);
        clinicRepository.findById(entry.getClinicId()).ifPresent(this::refreshClinicStats);
        broadcastSnapshot(entry.getClinicId());

        // Per-patient "you're next" push
        if (status == QueueStatus.CALLED) {
            try {
                messaging.convertAndSend(
                        "/topic/users/" + entry.getUserId(),
                        new UserNotification(
                                "CALLED",
                                "You're next — abeg come! (Ticket #" + entry.getQueueNumber() + ")",
                                entry.getId(),
                                0
                        )
                );
            } catch (Exception e) {
                System.err.println("STOMP user notify failed: " + e.getMessage());
            }
        }
        return entry;
    }

    // -----------------------------------------------------------------------
    // Broadcast helpers
    // -----------------------------------------------------------------------

    public void broadcastSnapshot(Long clinicId) {
        try {
            List<QueueEntry> waiting = queueRepository
                    .findByClinicIdAndStatusOrderByQueueNumberAsc(clinicId, QueueStatus.WAITING);
            messaging.convertAndSend(
                    "/topic/clinics/" + clinicId + "/queue",
                    new QueueSnapshot(clinicId, buildResponses(waiting), waiting.size(), Instant.now())
            );
        } catch (Exception e) {
            // Log but never let a WebSocket failure roll back the DB transaction
            System.err.println("STOMP broadcast failed for clinic " + clinicId + ": " + e.getMessage());
        }
    }

    public QueueEntryResponse toResponse(QueueEntry entry) {
        return new QueueEntryResponse(
                entry.getId(),
                entry.getClinicId(),
                entry.getUserId(),
                entry.getQueueNumber(),
                entry.getStatus().name(),
                positionOf(entry),
                entry.getPatientName(),
                entry.getJoinedAt()
        );
    }

    private List<QueueEntryResponse> buildResponses(List<QueueEntry> entries) {
        int pos = 1;
        // Pre-compute positions in a single pass (entries are already ordered)
        var result = new java.util.ArrayList<QueueEntryResponse>(entries.size());
        for (QueueEntry e : entries) {
            result.add(new QueueEntryResponse(
                    e.getId(), e.getClinicId(), e.getUserId(),
                    e.getQueueNumber(), e.getStatus().name(),
                    pos++, e.getPatientName(), e.getJoinedAt()
            ));
        }
        return result;
    }

    private void refreshClinicStats(Clinic clinic) {
        long waiting = queueRepository.countByClinicIdAndStatus(clinic.getId(), QueueStatus.WAITING);
        clinic.setCurrentQueueLength((int) waiting);
        clinic.setEstimatedWaitMinutes((int) Math.min(waiting * 10, 120));
        clinicRepository.save(clinic);
    }
}
