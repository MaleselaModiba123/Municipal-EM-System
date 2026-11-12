package za.ac.cput.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;

import java.time.*;
import java.util.*;

/** Explicit synthetic accounts for local portal testing; never resets existing accounts. */
@Service
public class DevelopmentAccountSeedService {
    public record SeedResult(String userId, String role, boolean created, String meterNumber, String state) {}
    private final UserRepository users;
    private final ZoneRepository zones;
    private final SmartMeterRepository meters;
    private final MeterReadingRepository readings;
    private final MeterLinkRequestRepository requests;
    private final UserService userService;
    private final SmartMeterService meterService;
    private final MeterLinkService links;
    private final ReadingService ingestion;
    private final AuditService audit;

    public DevelopmentAccountSeedService(UserRepository users, ZoneRepository zones, SmartMeterRepository meters,
            MeterReadingRepository readings, MeterLinkRequestRepository requests, UserService userService,
            SmartMeterService meterService, MeterLinkService links, ReadingService ingestion, AuditService audit) {
        this.users = users; this.zones = zones; this.meters = meters; this.readings = readings; this.requests = requests;
        this.userService = userService; this.meterService = meterService; this.links = links;
        this.ingestion = ingestion; this.audit = audit;
    }

    @Transactional
    public List<SeedResult> seed(int zoneId) {
        if (zoneId <= 0 || !zones.existsById(zoneId)) throw new IllegalArgumentException("Set ACCOUNT_SEED_ZONE_ID to an existing area ID.");
        List<SeedResult> results = new ArrayList<>();
        for (int i = 1; i <= 3; i++) results.add(staff(i, zoneId));
        for (int i = 1; i <= 5; i++) results.add(resident(i, zoneId));
        return results;
    }
    private Optional<User> existing(String id, String email, String role) {
        Optional<User> existing = users.findById(id);
        if (existing.isPresent() && (!email.equals(existing.get().getEmail()) || !role.equals(existing.get().getRole()))) {
            throw new IllegalStateException("Seed ID " + id + " belongs to a different account/role; no account is overwritten or promoted.");
        }
        return existing;
    }
    private SeedResult staff(int index, int zoneId) {
        String id = "990000000100" + index;
        String email = "staff" + index + "@municipal.example.test";
        if (existing(id, email, "ADMIN").isPresent()) return new SeedResult(id, "ADMIN", false, null, "PRESERVED");
        User staff = userService.create(new User(id, "Test Municipal Staff " + index, email, "StaffTest" + index + "!", zoneId, null));
        staff.setRole("ADMIN"); users.saveAndFlush(staff);
        audit.record("TEST_ACCOUNT_SEEDED", "USER", id, "Explicit development seed created a synthetic ADMIN account.");
        return new SeedResult(id, "ADMIN", true, null, "READY");
    }
    private SeedResult resident(int index, int zoneId) {
        String id = "990000000200" + index;
        String email = "resident" + index + "@municipal.example.test";
        String number = "CT-000200" + index;
        if (existing(id, email, "RESIDENT").isPresent()) return new SeedResult(id, "RESIDENT", false, number, "PRESERVED");
        String property = "DEV-ACCOUNT-PROPERTY-200" + index;
        SmartMeter meter = meters.findByMeterNumber(number).orElse(null);
        if (meter != null && (meter.isAssigned() || meter.getZoneId() != zoneId || !property.equals(meter.getHouseId())
                || meter.getStatus() != MeterStatus.INACTIVE || !readings.findByMeterIdOrderByRecordedAtDesc(meter.getMeterId()).isEmpty()
                || requests.findByPendingMeterId(meter.getMeterId()).isPresent())) {
            throw new IllegalStateException("Seed meter " + number + " has other ownership/history or provisioning; no existing meter is changed.");
        }
        if (meter == null) meter = meterService.create(new SmartMeter(number, zoneId, property, null));
        Address address = new Address(String.valueOf(index * 2), "Test Crescent", "Bellville", "Cape Town", "7530");
        userService.create(new User(id, "Test Resident " + index, email, "ResidentTest" + index + "!", zoneId, address));
        MeterLinkRequest request = links.submit(id, number);
        if (index <= 4) {
            links.review(request.getRequestId(), true, "Approved synthetic development account; no real property entitlement is asserted.");
            LocalDateTime baseline = LocalDate.now(ZoneId.of("Africa/Johannesburg")).minusDays(4).atTime(9, 0);
            double counter = 1000 + index * 100;
            ingestion.record(meter.getMeterId(), counter, baseline);
            double[][] consumption = {{8, 10, 9}, {14, 12, 16}, {20, 35, 25}, {40, 45, 50}};
            for (int day = 0; day < 3; day++) {
                counter += consumption[index - 1][day];
                ingestion.record(meter.getMeterId(), counter, baseline.plusDays(day + 1));
            }
        }
        audit.record("TEST_ACCOUNT_SEEDED", "USER", id, index <= 4 ? "Synthetic resident with approved meter and sample reading history." : "Synthetic resident with a pending municipal approval request.");
        return new SeedResult(id, "RESIDENT", true, number, index <= 4 ? "ASSIGNED" : "PENDING");
    }
}
