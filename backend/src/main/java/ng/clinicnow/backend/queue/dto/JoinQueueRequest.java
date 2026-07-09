package ng.clinicnow.backend.queue.dto;

import jakarta.validation.constraints.NotNull;

public record JoinQueueRequest(
        @NotNull(message = "clinicId is required")
        Long clinicId
) {}