package ng.clinicnow.backend.auth.dto;

public record AuthResponse(
        String token,
        Long userId,
        String fullName,
        String email,
        String role,
        String otpCode   // non-null only after register (dev demo mode); null on login
) {}