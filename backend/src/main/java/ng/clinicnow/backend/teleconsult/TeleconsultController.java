package ng.clinicnow.backend.teleconsult;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teleconsult")
public class TeleconsultController {

    private final TeleconsultService service;

    public TeleconsultController(TeleconsultService service) {
        this.service = service;
    }

    /** Patient creates / re-uses a session. */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> create(Authentication auth) {
        Long userId = extractUserId(auth);
        return ResponseEntity.ok(service.getOrCreateDemo(userId));
    }

    /** Staff joins the latest active session. */
    @GetMapping("/latest")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> latest() {
        return ResponseEntity.ok(service.latestActive());
    }

    /** Staff joins by channel name. */
    @PostMapping("/join")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> joinAsStaff(
            @RequestBody Map<String, String> body,
            Authentication auth) {
        Long staffId = extractUserId(auth);
        String channel = body.getOrDefault("channelName", "demo-consult-1");
        return ResponseEntity.ok(service.joinAsStaff(channel, staffId));
    }

    private Long extractUserId(Authentication auth) {
        // The JWT subject is the user's email; we use a simple hash for demo
        // In production, store userId in JWT claims.
        try {
            return (long) auth.getName().hashCode() & 0xFFFFFFFFL;
        } catch (Exception e) {
            return 1L;
        }
    }
}