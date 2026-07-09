package ng.clinicnow.backend.auth;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class OtpService {

    private static final int EXPIRY_MINUTES = 10;
    private final OtpRepository otpRepository;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpRepository otpRepository) {
        this.otpRepository = otpRepository;
    }

    public String generate(String email) {
        otpRepository.deleteAllByEmail(email);

        String code = String.format("%06d", random.nextInt(1_000_000));

        OtpToken token = new OtpToken();
        token.setEmail(email);
        token.setCode(code);
        token.setExpiresAt(Instant.now().plus(EXPIRY_MINUTES, ChronoUnit.MINUTES));
        otpRepository.save(token);

        return code;
    }

    public void verify(String email, String code) {
        OtpToken token = otpRepository
                .findTopByEmailAndUsedFalseOrderByExpiresAtDesc(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "No OTP found for this email. Please request a new one."));

        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP has expired. Please request a new one.");
        }

        if (!token.getCode().equals(code.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Incorrect OTP. Please try again.");
        }

        token.setUsed(true);
        otpRepository.save(token);
    }
}