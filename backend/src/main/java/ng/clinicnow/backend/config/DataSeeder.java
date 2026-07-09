package ng.clinicnow.backend.config;

import ng.clinicnow.backend.clinic.Clinic;
import ng.clinicnow.backend.clinic.ClinicRepository;
import ng.clinicnow.backend.queue.QueueEntry;
import ng.clinicnow.backend.queue.QueueRepository;
import ng.clinicnow.backend.queue.QueueStatus;
import ng.clinicnow.backend.user.Role;
import ng.clinicnow.backend.user.User;
import ng.clinicnow.backend.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final ClinicRepository clinicRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final QueueRepository queueRepository;

    public DataSeeder(ClinicRepository clinicRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      QueueRepository queueRepository) {
        this.clinicRepository = clinicRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.queueRepository = queueRepository;
    }

    @Override
    public void run(String... args) {
        if (clinicRepository.count() == 0) {
            clinicRepository.saveAll(List.of(
                clinic("Olabisi Onabanjo Health Centre",
                        "Beside Sango Market, Ado-Odo Ota Road", "Sango Otta", "Ogun", "Ogun State",
                        "+2348012345601",
                        List.of("General consultation", "Antenatal", "Immunisation", "Malaria test"),
                        List.of("NHIA", "Hygeia HMO", "Avon HMO"),
                        "08:00", "20:00", false, 1500, 800, 4.6, 128, 7, 56),

                clinic("Ikorodu General Hospital",
                        "17 Ayangburen Road, Ikorodu", "Ikorodu", "Lagos", "Lagos State",
                        "+2348012345602",
                        List.of("General consultation", "Antenatal", "Paediatrics", "Family planning", "Lab tests"),
                        List.of("NHIA", "Lagos State Health Scheme", "Reliance HMO"),
                        "00:00", "23:59", true, 2000, 1000, 4.4, 312, 14, 112),

                clinic("Choba Community Clinic",
                        "University of Port Harcourt Road, Choba", "Choba", "Port Harcourt", "Rivers State",
                        "+2348012345603",
                        List.of("General consultation", "Antenatal", "Immunisation"),
                        List.of("NHIA", "Hygeia HMO"),
                        "07:30", "18:30", false, 1200, 600, 4.7, 84, 3, 24),

                clinic("Rumuokoro Medical Centre",
                        "12 Iwofe Road, Rumuokoro", "Rumuokoro", "Port Harcourt", "Rivers State",
                        "+2348012345604",
                        List.of("General consultation", "Maternity", "Surgery", "Pharmacy"),
                        List.of("NHIA", "Avon HMO", "Total Health Trust"),
                        "08:00", "21:00", false, 2500, 1200, 4.3, 196, 11, 88),

                clinic("New Era Family Clinic",
                        "24 Aba-Owerri Road, Aba", "Aba", "Aba", "Abia State",
                        "+2348012345605",
                        List.of("General consultation", "Antenatal", "Lab tests"),
                        List.of("NHIA"),
                        "08:30", "17:30", false, 1000, 500, 4.5, 47, 5, 40)
            ));
        }

        // Demo accounts (CLAUDE.md §3)
        if (!userRepository.existsByEmail("manniboh@gmail.com")) {
            userRepository.save(user("Manni (Admin)", "manniboh@gmail.com", "dylan/px4tm", "08000000001", Role.ADMIN));
        }
        if (!userRepository.existsByEmail("admin@demo")) {
            userRepository.save(user("Demo Admin", "admin@demo", "Password123", "08000000010", Role.ADMIN));
        }
        if (!userRepository.existsByEmail("staff@demo")) {
            userRepository.save(user("Demo Staff", "staff@demo", "Password123", "08000000011", Role.STAFF));
        }
        if (!userRepository.existsByEmail("patient@demo")) {
            userRepository.save(user("Demo Patient", "patient@demo", "Password123", "08000000012", Role.PATIENT));
        }
        if (!userRepository.existsByEmail("patient@clinicnow.ng")) {
            userRepository.save(user("Ada Okafor", "patient@clinicnow.ng", "password", "08000000002", Role.PATIENT));
        }

        // Seed demo queue entries so the board is alive on demo day
        Long demoClinicId = clinicRepository.findAll().stream()
                .filter(c -> c.getName().contains("Ikorodu"))
                .findFirst()
                .map(Clinic::getId)
                .orElse(1L);
        if (queueRepository.countByClinicIdAndStatus(demoClinicId, QueueStatus.WAITING) == 0) {
            String[][] patients = {
                {"Adaeze Okonkwo", "General consultation"},
                {"Emeka Nwosu",    "Malaria test"},
                {"Fatima Aliyu",   "Antenatal check-up"},
                {"Chukwudi Obi",   "Blood pressure check"},
                {"Ngozi Eze",      "Immunisation"},
                {"Tunde Adeyemi",  "Follow-up: diabetes"},
                {"Aisha Musa",     "Family planning"},
                {"Bola Oduya",     "General consultation"},
            };
            // Use the demo patient user ID if available, otherwise 0
            Long patientUserId = userRepository.findByEmail("patient@demo")
                    .map(User::getId).orElse(0L);
            for (int i = 0; i < patients.length; i++) {
                QueueEntry e = new QueueEntry();
                e.setClinicId(demoClinicId);
                e.setUserId(patientUserId);
                e.setPatientName(patients[i][0]);
                e.setQueueNumber(i + 1);
                e.setStatus(QueueStatus.WAITING);
                e.setJoinedAt(Instant.now().minus(patients.length - i, ChronoUnit.MINUTES));
                queueRepository.save(e);
            }
        }

        // Fix any existing rows that were incorrectly seeded with STAFF instead of ADMIN
        for (String adminEmail : List.of("admin@demo", "manniboh@gmail.com")) {
            userRepository.findByEmail(adminEmail).ifPresent(u -> {
                if (u.getRole() != Role.ADMIN) {
                    u.setRole(Role.ADMIN);
                    userRepository.save(u);
                }
            });
        }
    }

    private Clinic clinic(String name, String address, String area, String city, String state,
                          String phone, List<String> services, List<String> hmos,
                          String openHour, String closeHour, boolean open24h,
                          int consultFee, int teleFee, double rating, int reviewCount,
                          int queueLength, int waitMinutes) {
        Clinic c = new Clinic();
        c.setName(name);
        c.setAddress(address);
        c.setArea(area);
        c.setCity(city);
        c.setState(state);
        c.setPhone(phone);
        c.setServices(new java.util.ArrayList<>(services));
        c.setAcceptedHmos(new java.util.ArrayList<>(hmos));
        c.setOpenHour(openHour);
        c.setCloseHour(closeHour);
        c.setIsOpen24h(open24h);
        c.setConsultationFeeNaira(consultFee);
        c.setTeleconsultFeeNaira(teleFee);
        c.setRating(rating);
        c.setReviewCount(reviewCount);
        c.setCurrentQueueLength(queueLength);
        c.setEstimatedWaitMinutes(waitMinutes);
        c.setAcceptsTeleconsult(true);
        return c;
    }

    private User user(String name, String email, String rawPassword, String phone, Role role) {
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setPhone(phone);
        u.setRole(role);
        return u;
    }
}
