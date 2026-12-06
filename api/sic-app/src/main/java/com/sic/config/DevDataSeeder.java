package com.sic.config;

import com.sic.auth.domain.Role;
import com.sic.auth.domain.User;
import com.sic.auth.repository.UserRepository;
import com.sic.auth.service.AccountService;
import com.sic.core.heretic.Heretic;
import com.sic.core.heretic.HereticRepository;
import com.sic.core.heretic.HereticSin;
import com.sic.core.heretic.HereticSinRepository;
import com.sic.core.heretic.HereticStatus;
import com.sic.core.heretic.SeverityLevel;
import com.sic.core.heretic.Sin;
import com.sic.core.heretic.SinRepository;
import com.sic.core.interrogation.Inquisitor;
import com.sic.core.interrogation.InquisitorRepository;
import com.sic.core.interrogation.Interrogation;
import com.sic.core.interrogation.InterrogationRecord;
import com.sic.core.interrogation.InterrogationRecordRepository;
import com.sic.core.interrogation.InterrogationRepository;
import com.sic.core.inventory.InterrogationRoom;
import com.sic.core.inventory.InterrogationRoomRepository;
import com.sic.core.inventory.InventoryItem;
import com.sic.core.inventory.InventoryItemRepository;
import com.sic.core.inventory.ItemCondition;
import com.sic.core.inventory.RoomInventory;
import com.sic.core.inventory.RoomInventoryRepository;
import com.sic.core.inventory.RoomStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Optional idempotent development data seeder activated only when sic.dev.seed.enabled=true.
 * Populates a ready-to-use local dataset for Docker Compose, HolyC client integration, and Swagger UI.
 *
 * @brief Conditional development dataset seeder for local testing.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@ConditionalOnProperty(name = "sic.dev.seed.enabled", havingValue = "true")
public class DevDataSeeder implements ApplicationRunner {

    private static final String DEFAULT_ADMIN_USERNAME = "admin";
    private static final String DEFAULT_ADMIN_EMAIL = "admin@sic.local";
    private static final String DEFAULT_ADMIN_PASSWORD = "AdminPass1234!";

    private final AccountService accountService;
    private final UserRepository userRepository;
    private final InquisitorRepository inquisitorRepository;
    private final InterrogationRoomRepository roomRepository;
    private final InventoryItemRepository itemRepository;
    private final RoomInventoryRepository roomInventoryRepository;
    private final SinRepository sinRepository;
    private final HereticRepository hereticRepository;
    private final HereticSinRepository hereticSinRepository;
    private final InterrogationRepository interrogationRepository;
    private final InterrogationRecordRepository recordRepository;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;

    /**
     * Constructs the development data seeder with required repositories and bootstrap fallback credentials.
     *
     * @brief Inject domain repositories and optional bootstrap admin defaults.
     * @param accountService Account creation service encoding passwords with BCrypt.
     * @param userRepository User account repository.
     * @param inquisitorRepository Inquisitor repository.
     * @param roomRepository Interrogation room repository.
     * @param itemRepository Inventory item repository.
     * @param roomInventoryRepository Room inventory assignment repository.
     * @param sinRepository Sin dictionary repository.
     * @param hereticRepository Heretic repository.
     * @param hereticSinRepository Heretic-sin association repository.
     * @param interrogationRepository Interrogation session repository.
     * @param recordRepository Interrogation protocol record repository.
     * @param bootstrapUsername Optional bootstrap admin username from configuration.
     * @param bootstrapEmail Optional bootstrap admin email from configuration.
     * @param bootstrapPassword Optional bootstrap admin password from configuration.
     */
    public DevDataSeeder(
            AccountService accountService,
            UserRepository userRepository,
            InquisitorRepository inquisitorRepository,
            InterrogationRoomRepository roomRepository,
            InventoryItemRepository itemRepository,
            RoomInventoryRepository roomInventoryRepository,
            SinRepository sinRepository,
            HereticRepository hereticRepository,
            HereticSinRepository hereticSinRepository,
            InterrogationRepository interrogationRepository,
            InterrogationRecordRepository recordRepository,
            @Value("${sic.auth.bootstrap.username:}") String bootstrapUsername,
            @Value("${sic.auth.bootstrap.email:}") String bootstrapEmail,
            @Value("${sic.auth.bootstrap.password:}") String bootstrapPassword) {
        this.accountService = accountService;
        this.userRepository = userRepository;
        this.inquisitorRepository = inquisitorRepository;
        this.roomRepository = roomRepository;
        this.itemRepository = itemRepository;
        this.roomInventoryRepository = roomInventoryRepository;
        this.sinRepository = sinRepository;
        this.hereticRepository = hereticRepository;
        this.hereticSinRepository = hereticSinRepository;
        this.interrogationRepository = interrogationRepository;
        this.recordRepository = recordRepository;
        this.adminUsername = fallbackIfBlank(bootstrapUsername, DEFAULT_ADMIN_USERNAME);
        this.adminEmail = fallbackIfBlank(bootstrapEmail, DEFAULT_ADMIN_EMAIL);
        this.adminPassword = fallbackIfBlank(bootstrapPassword, DEFAULT_ADMIN_PASSWORD);
    }

    /**
     * Executes idempotent development dataset seeding on application startup.
     *
     * @brief Run development data seeding when the application starts.
     * @param args Incoming Spring Boot application arguments.
     */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seed();
    }

    /**
     * Idempotently inserts baseline sample records (1 inquisitor, 2 rooms, 3 items with assignments,
     * 3 heresy types, 3 heretics, and 1 interrogation with protocol record).
     *
     * @brief Populate sample development records without duplicating existing rows.
     */
    @Transactional
    public void seed() {
        User adminUser = ensureAdminUser();

        Inquisitor inquisitor = ensureInquisitor(
                adminUser.getId(), "Tomas de Torquemada", "Grand Inquisitor", "Prior of Santa Cruz");

        InterrogationRoom chamberA1 = ensureRoom("Chamber A-1", -1, 4, RoomStatus.AVAILABLE);
        InterrogationRoom chamberB2 = ensureRoom("Chamber B-2", -2, 6, RoomStatus.AVAILABLE);

        InventoryItem shackles = ensureItem("Iron Shackles", "Restraints", ItemCondition.GOOD, 12);
        InventoryItem sealStamp = ensureItem("Wax Seal Stamp", "Documentation", ItemCondition.NEW, 5);
        InventoryItem quillSet = ensureItem("Ledger Quill Set", "Documentation", ItemCondition.GOOD, 8);

        ensureRoomAssignment(chamberA1, shackles, 4, LocalDate.of(2026, 11, 1));
        ensureRoomAssignment(chamberA1, sealStamp, 2, LocalDate.of(2026, 11, 15));
        ensureRoomAssignment(chamberB2, quillSet, 3, LocalDate.of(2026, 11, 20));

        Sin alchemy = ensureSin(
                "Alchemy", SeverityLevel.SEVERE, "Unauthorized transmutation and forbidden treatises");
        Sin astronomy = ensureSin(
                "Forbidden Astronomy", SeverityLevel.MODERATE, "Promoting heliocentric charts without consent");
        Sin blasphemy = ensureSin(
                "Blasphemy", SeverityLevel.CAPITAL, "Public denial of tribunal doctrine");

        Heretic mateo = ensureHeretic(
                "Mateo", "Cruz", 34, true, "El Alquimista", "Toledo",
                HereticStatus.UNDER_INVESTIGATION, "Pending", LocalDate.of(2026, 11, 10));
        Heretic elena = ensureHeretic(
                "Elena", "Navarro", 29, true, null, "Seville",
                HereticStatus.CONVICTED, "Penance", LocalDate.of(2026, 11, 12));
        Heretic diego = ensureHeretic(
                "Diego", "Morales", 41, false, "The Skeptic", "Cordoba",
                HereticStatus.IMPRISONED, "Stake", LocalDate.of(2026, 11, 14));

        ensureHereticSin(mateo, alchemy, "Brother Miguel");
        ensureHereticSin(elena, astronomy, "Watch Captain");
        ensureHereticSin(diego, blasphemy, "Parish Clerk");

        Interrogation session = ensureInterrogation(
                mateo,
                inquisitor,
                chamberA1,
                1,
                Instant.parse("2026-11-20T10:00:00Z"),
                Instant.parse("2026-11-20T11:30:00Z"),
                "Formal questioning and ledger review",
                false,
                "Adjourned");

        ensureInitialRecord(
                session,
                adminUser.getId(),
                "Session 1 opened. Accused denied possession of forbidden alchemical manuscripts.");
    }

    private User ensureAdminUser() {
        return userRepository.findByUsername(adminUsername)
                .or(() -> userRepository.findAll().stream()
                        .filter(existing -> existing.getEmail().equalsIgnoreCase(adminEmail))
                        .findFirst())
                .orElseGet(() -> accountService.create(adminUsername, adminEmail, adminPassword, Role.ROLE_ADMIN));
    }

    private Inquisitor ensureInquisitor(Long userId, String fullName, String rank, String title) {
        return inquisitorRepository.findByUserId(userId).orElseGet(() -> {
            Inquisitor entity = new Inquisitor();
            entity.setUserId(userId);
            entity.setFullName(fullName);
            entity.setRank(rank);
            entity.setTitle(title);
            return inquisitorRepository.save(entity);
        });
    }

    private InterrogationRoom ensureRoom(String roomNumber, int dungeonLevel, int capacity, RoomStatus status) {
        return roomRepository.findByRoomNumberIgnoreCase(roomNumber).orElseGet(() -> {
            InterrogationRoom room = new InterrogationRoom();
            room.setRoomNumber(roomNumber);
            room.setDungeonLevel(dungeonLevel);
            room.setCapacity(capacity);
            room.setStatus(status);
            return roomRepository.save(room);
        });
    }

    private InventoryItem ensureItem(String itemName, String category, ItemCondition condition, int quantity) {
        return itemRepository.findByItemNameIgnoreCase(itemName).orElseGet(() -> {
            InventoryItem item = new InventoryItem();
            item.setItemName(itemName);
            item.setCategory(category);
            item.setCondition(condition);
            item.setQuantity(quantity);
            return itemRepository.save(item);
        });
    }

    private void ensureRoomAssignment(
            InterrogationRoom room, InventoryItem item, int quantityAssigned, LocalDate lastInspected) {
        if (!roomInventoryRepository.existsByRoomIdAndItemId(room.getId(), item.getId())) {
            roomInventoryRepository.save(new RoomInventory(room, item, quantityAssigned, lastInspected));
        }
    }

    private Sin ensureSin(String heresyType, SeverityLevel severity, String description) {
        return sinRepository.findByHeresyTypeIgnoreCase(heresyType)
                .orElseGet(() -> sinRepository.save(new Sin(heresyType, severity, description)));
    }

    private Heretic ensureHeretic(
            String firstName,
            String lastName,
            int age,
            boolean baptized,
            String alias,
            String originPlace,
            HereticStatus status,
            String verdict,
            LocalDate registrationDate) {
        return hereticRepository.findAll().stream()
                .filter(existing -> existing.getFirstName().equalsIgnoreCase(firstName)
                        && existing.getLastName().equalsIgnoreCase(lastName))
                .findFirst()
                .orElseGet(() -> {
                    Heretic heretic = new Heretic();
                    heretic.setFirstName(firstName);
                    heretic.setLastName(lastName);
                    heretic.setAge(age);
                    heretic.setBaptized(baptized);
                    heretic.setAlias(alias);
                    heretic.setOriginPlace(originPlace);
                    heretic.setStatus(status);
                    heretic.setVerdict(verdict);
                    heretic.setRegistrationDate(registrationDate);
                    return hereticRepository.save(heretic);
                });
    }

    private void ensureHereticSin(Heretic heretic, Sin sin, String reportedBy) {
        boolean exists = hereticSinRepository.findByHereticIdOrderByIdAsc(heretic.getId()).stream()
                .anyMatch(link -> link.getSin().getId().equals(sin.getId()));
        if (!exists) {
            hereticSinRepository.save(new HereticSin(heretic, sin, null, reportedBy));
        }
    }

    private Interrogation ensureInterrogation(
            Heretic heretic,
            Inquisitor inquisitor,
            InterrogationRoom room,
            int sessionNumber,
            Instant startTime,
            Instant endTime,
            String methods,
            boolean confessionObtained,
            String verdict) {
        if (interrogationRepository.existsByHereticIdAndSessionNumber(heretic.getId(), sessionNumber)) {
            return interrogationRepository.findByRoomId(room.getId()).stream()
                    .filter(item -> item.getHeretic().getId().equals(heretic.getId())
                            && item.getSessionNumber().equals(sessionNumber))
                    .findFirst()
                    .orElseThrow();
        }
        Interrogation entity = new Interrogation();
        entity.setHeretic(heretic);
        entity.setInquisitor(inquisitor);
        entity.setRoom(room);
        entity.setSessionNumber(sessionNumber);
        entity.setStartTime(startTime);
        entity.setEndTime(endTime);
        entity.setMethods(methods);
        entity.setConfessionObtained(confessionObtained);
        entity.setVerdict(verdict);
        return interrogationRepository.save(entity);
    }

    private void ensureInitialRecord(Interrogation interrogation, Long scribeUserId, String transcript) {
        if (recordRepository.findByInterrogationIdOrderByIdAsc(interrogation.getId()).isEmpty()) {
            recordRepository.save(new InterrogationRecord(interrogation, scribeUserId, transcript));
        }
    }

    private static String fallbackIfBlank(String configured, String fallback) {
        return (configured == null || configured.isBlank()) ? fallback : configured.trim();
    }
}
