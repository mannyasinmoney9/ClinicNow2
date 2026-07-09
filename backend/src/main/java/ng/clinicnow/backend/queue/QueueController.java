package ng.clinicnow.backend.queue;

import jakarta.validation.Valid;
import ng.clinicnow.backend.queue.dto.JoinQueueRequest;
import ng.clinicnow.backend.queue.dto.QueueEntryResponse;
import ng.clinicnow.backend.user.User;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    public QueueEntryResponse join(@Valid @RequestBody JoinQueueRequest request,
                                   @AuthenticationPrincipal User user) {
        return queueService.toResponse(queueService.join(request.clinicId(), user));
    }

    @GetMapping("/me")
    public QueueEntryResponse me(@AuthenticationPrincipal User user) {
        return queueService.toResponse(queueService.myCurrent(user));
    }

    /** How many patients are ahead of this entry in the queue. */
    @GetMapping("/ahead")
    public Map<String, Integer> ahead(@RequestParam Long entryId) {
        return Map.of("aheadCount", queueService.aheadCount(entryId));
    }

    @GetMapping("/clinic/{clinicId}")
    public List<QueueEntryResponse> clinicQueue(@PathVariable Long clinicId) {
        return queueService.clinicQueue(clinicId).stream()
                .map(queueService::toResponse)
                .toList();
    }

    @PostMapping("/{entryId}/call")
    public QueueEntryResponse call(@PathVariable Long entryId) {
        return queueService.toResponse(queueService.updateStatus(entryId, QueueStatus.CALLED));
    }

    @PostMapping("/{entryId}/done")
    public QueueEntryResponse done(@PathVariable Long entryId) {
        return queueService.toResponse(queueService.updateStatus(entryId, QueueStatus.DONE));
    }

    @PostMapping("/{entryId}/noshow")
    public QueueEntryResponse noShow(@PathVariable Long entryId) {
        return queueService.toResponse(queueService.updateStatus(entryId, QueueStatus.NO_SHOW));
    }
}
