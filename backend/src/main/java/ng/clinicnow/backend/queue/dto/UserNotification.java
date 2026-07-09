package ng.clinicnow.backend.queue.dto;

/**
 * Per-patient push sent to /topic/users/{userId} for "you're next" events.
 */
public record UserNotification(
        String event,   // "CALLED" | "SEEN" | "QUEUE_UPDATE"
        String message, // human-readable (shown as local notification)
        Long entryId,
        int position
) {}
