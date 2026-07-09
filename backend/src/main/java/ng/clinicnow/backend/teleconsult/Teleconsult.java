package ng.clinicnow.backend.teleconsult;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "teleconsult")
@Getter @Setter @NoArgsConstructor
public class Teleconsult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long patientId;

    private Long staffId;

    @Column(nullable = false, unique = true)
    private String channelName;

    @Column(nullable = false)
    private String status; // PENDING | ACTIVE | ENDED

    private Long feeKobo;

    private boolean paid = false;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    private Instant startedAt;
    private Instant endedAt;
}