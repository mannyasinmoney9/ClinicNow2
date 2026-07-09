package ng.clinicnow.backend.auth;

import jakarta.validation.Valid;
import ng.clinicnow.backend.auth.dto.AuthResponse;
import ng.clinicnow.backend.auth.dto.LoginRequest;
import ng.clinicnow.backend.auth.dto.RegisterRequest;
import ng.clinicnow.backend.auth.dto.VerifyOtpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    public AuthController(AuthService authService, OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/verify-otp")
    public AuthResponse verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        otpService.verify(request.email(), request.code());
        return authService.verifyOtpAndAuthenticate(request.email());
    }

    @PostMapping("/resend-otp")
    public Map<String, String> resendOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Email is required");
        }
        String code = otpService.generate(email);
        // In production this would be emailed; for demo, return in body
        return Map.of("message", "OTP sent", "otpCode", code);
    }
}