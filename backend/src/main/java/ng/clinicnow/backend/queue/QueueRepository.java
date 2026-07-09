package ng.clinicnow.backend.queue;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QueueRepository extends JpaRepository<QueueEntry, Long> {

    List<QueueEntry> findByClinicIdAndStatusOrderByQueueNumberAsc(Long clinicId, QueueStatus status);

    Optional<QueueEntry> findFirstByUserIdAndStatusOrderByJoinedAtDesc(Long userId, QueueStatus status);

    long countByClinicIdAndStatus(Long clinicId, QueueStatus status);

    Optional<QueueEntry> findFirstByClinicIdOrderByQueueNumberDesc(Long clinicId);
}
