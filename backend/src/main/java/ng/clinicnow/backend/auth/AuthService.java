package ng.clinicnow.backend.auth;

import ng.clinicnow.backend.auth.dto.AuthResponse;
import ng.clinicnow.backend.auth.dto.LoginRequest;
import ng.clinicnow.backend.auth.dto.RegisterRequest;
import ng.clinicnow.backend.security.JwtService;
import ng.clinicnow.backend.user.Role;
import ng.clinicnow.backend.user.User;
import ng.clinicnow.backend.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       OtpService otpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        // Determine role: ADMIN only if explicitly seeded; new signups can be PATIENT or STAFF
        Role role = Role.PATIENT;
        if ("STAFF".equalsIgnoreCase(request.role())) {
            role = Role.STAFF;
        }
        // Never allow self-assigning ADMIN via registration

        User user = new User();
        user.setFullName(request.fullName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone());
        user.setRole(role);
        userRepository.save(user);

        String otpCode = otpService.generate(user.getEmail());
        return toResponse(user, otpCode);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        return toResponse(user, null); // no OTP on login
    }

    public AuthResponse verifyOtpAndAuthenticate(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return toResponse(user, null);
    }

    private AuthResponse toResponse(User user, String otpCode) {
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getId(), user.getFullName(),
                user.getEmail(), user.getRole().name(), otpCode);
    }
}