package ng.clinicnow.backend.teleconsult;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class TeleconsultService {

    private final TeleconsultRepository repo;

    public TeleconsultService(TeleconsultRepository repo) {
        this.repo = repo;
    }

    /** Create a new teleconsult session for the patient. */
    public Map<String, Object> create(Long patientId) {
        var t = new Teleconsult();
        t.setPatientId(patientId);
        t.setStatus("PENDING");
        t.setFeeKobo(50000L); // ₦500
        // Channel name: cn-<patientId>-<epoch-millis>
        t.setChannelName("cn-" + patientId + "-" + System.currentTimeMillis());
        repo.save(t);
        return toMap(t);
    }

    /**
     * Get or create the active demo session (for the demo script where
     * patient and staff use the same screen-visible channel).
     */
    public Map<String, Object> getOrCreateDemo(Long patientId) {
        // Reuse most-recent PENDING/ACTIVE session for this patient if within 10 min
        var existing = repo.findTopByPatientIdAndStatusOrderByCreatedAtDesc(patientId, "PENDING")
                .or(() -> repo.findTopByPatientIdAndStatusOrderByCreatedAtDesc(patientId, "ACTIVE"));

        if (existing.isPresent()) {
            var t = existing.get();
            if (t.getCreatedAt().isAfter(Instant.now().minusSeconds(600))) {
                return toMap(t);
            }
        }
        return create(patientId);
    }

    /** Staff joins a session by channel name — marks it ACTIVE. */
    public Map<String, Object> joinAsStaff(String channelName, Long staffId) {
        var t = repo.findAll().stream()
                .filter(x -> x.getChannelName().equals(channelName))
                .findFirst()
                .orElseGet(() -> {
                    var fresh = new Teleconsult();
                    fresh.setPatientId(0L);
                    fresh.setStatus("ACTIVE");
                    fresh.setChannelName(channelName);
                    return fresh;
                });
        t.setStaffId(staffId);
        t.setStatus("ACTIVE");
        t.setStartedAt(Instant.now());
        repo.save(t);
        return toMap(t);
    }

    /** Get the latest active session (for the staff "join latest" button). */
    public Map<String, Object> latestActive() {
        return repo.findTopByStatusOrderByCreatedAtDesc("ACTIVE")
                .or(() -> repo.findTopByStatusOrderByCreatedAtDesc("PENDING"))
                .map(this::toMap)
                .orElse(Map.of("channelName", "demo-consult-1", "status", "PENDING"));
    }

    private Map<String, Object> toMap(Teleconsult t) {
        return Map.of(
                "id",          t.getId() == null ? 0L : t.getId(),
                "channelName", t.getChannelName(),
                "status",      t.getStatus(),
                "feeKobo",     t.getFeeKobo() == null ? 0L : t.getFeeKobo(),
                "paid",        t.isPaid()
        );
    }
}