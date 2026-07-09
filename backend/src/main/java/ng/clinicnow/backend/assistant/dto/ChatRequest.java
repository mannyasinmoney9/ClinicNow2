package ng.clinicnow.backend.assistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ChatRequest(
        @NotBlank @Size(max = 1000) String message,
        List<HistoryItem> history,
        String locale   // "en" | "pcm" — optional hint
) {}