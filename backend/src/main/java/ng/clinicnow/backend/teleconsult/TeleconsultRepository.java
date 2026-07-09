package ng.clinicnow.backend.teleconsult;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeleconsultRepository extends JpaRepository<Teleconsult, Long> {
    Optional<Teleconsult> findTopByPatientIdAndStatusOrderByCreatedAtDesc(Long patientId, String status);
    Optional<Teleconsult> findTopByStatusOrderByCreatedAtDesc(String status);
}