package ng.clinicnow.backend.queue.dto;

import java.time.Instant;

public record QueueEntryResponse(
        Long id,
        Long clinicId,
        Long userId,
        int queueNumber,
        String status,
        int position,
        String patientName,
        Instant joinedAt
) {}
