package za.ac.cput.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import za.ac.cput.service.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest @Transactional
class DevelopmentAccountSeedTest {
    @Autowired DevelopmentAccountSeedService seeder;
    @Autowired ApplicationContext context;
    @Autowired UserRepository users;
    @Autowired ZoneRepository zones;
    @Autowired SmartMeterRepository meters;
    @Autowired MeterReadingRepository readings;
    @Autowired UsageRecordRepository usage;
    @Autowired MeterLinkRequestRepository requests;
    @Autowired AlertRepository alerts;
    @Autowired UserService userService;
    private int area() { return zones.save(new Zone("Northern Suburbs", "Bellville")).getZoneId(); }

    @Test void disabledByDefault() { assertTrue(context.getBeansOfType(DevelopmentAccountSeed.class).isEmpty()); }

    @Test void seedsRolesHashedCredentialsHistoriesAndApprovalQueueAndPreservesThemOnRepeat() {
        int zoneId = area();
        var result = seeder.seed(zoneId);
        assertEquals(8, result.size());
        assertEquals(3, result.stream().filter(r -> r.role().equals("ADMIN")).count());
        assertEquals(5, result.stream().filter(r -> r.role().equals("RESIDENT")).count());
        var encoder = new BCryptPasswordEncoder();
        for (int i = 1; i <= 3; i++) {
            var staff = users.findById("990000000100" + i).orElseThrow();
            assertEquals("ADMIN", staff.getRole());
            assertTrue(encoder.matches("StaffTest" + i + "!", staff.getPassword()));
        }
        for (int i = 1; i <= 5; i++) {
            var resident = users.findById("990000000200" + i).orElseThrow();
            assertEquals("RESIDENT", resident.getRole());
            assertTrue(encoder.matches("ResidentTest" + i + "!", resident.getPassword()));
        }
        assertEquals(16, readings.count());
        assertEquals(12, usage.count());
        assertEquals(1, requests.countByStatus(MeterLinkRequest.Status.PENDING));
        assertEquals(4, alerts.count());
        assertEquals(27, usage.findByUserId("9900000002001").stream().mapToDouble(UsageRecord::getUsageKwh).sum());
        assertNull(meters.findByMeterNumber("CT-0002005").orElseThrow().getUserId());
        var staff = users.findById("9900000001001").orElseThrow();
        staff.setPassword(encoder.encode("ChangedPassword123!")); staff.setName("Edited Staff"); users.saveAndFlush(staff);
        long requestCount = requests.count();
        var again = seeder.seed(zoneId);
        assertTrue(again.stream().noneMatch(DevelopmentAccountSeedService.SeedResult::created));
        assertTrue(encoder.matches("ChangedPassword123!", users.findById(staff.getUserId()).orElseThrow().getPassword()));
        assertEquals("Edited Staff", users.findById(staff.getUserId()).orElseThrow().getName());
        assertEquals(requestCount, requests.count()); assertEquals(16, readings.count()); assertEquals(12, usage.count());
    }

    @Test void neverPromotesAnExistingResidentWithAConflictingSeedId() {
        int zoneId = area();
        userService.create(new User("9900000001001", "Existing resident", "existing@example.test", "ExistingPass123!", zoneId, null));
        assertThrows(IllegalStateException.class, () -> seeder.seed(zoneId));
        assertEquals("RESIDENT", users.findById("9900000001001").orElseThrow().getRole());
        assertEquals(0, meters.count());
    }

    @Test void rejectsMissingAreaBeforeCreatingAccounts() {
        long count = users.count();
        assertThrows(IllegalArgumentException.class, () -> seeder.seed(0));
        assertEquals(count, users.count());
    }
}
