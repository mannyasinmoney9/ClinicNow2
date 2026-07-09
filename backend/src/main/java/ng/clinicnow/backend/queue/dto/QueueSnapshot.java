package ng.clinicnow.backend.queue.dto;

import java.time.Instant;
import java.util.List;

/**
 * Full queue snapshot broadcast to /topic/clinics/{id}/queue on every change.
 * Clients treat this as authoritative — no incremental patches needed.
 */
public record QueueSnapshot(
        Long clinicId,
        List<QueueEntryResponse> entries,
        int totalWaiting,
        Instant broadcastedAt
) {}
