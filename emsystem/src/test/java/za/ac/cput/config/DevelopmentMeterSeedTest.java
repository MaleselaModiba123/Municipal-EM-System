package za.ac.cput.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import za.ac.cput.service.MeterSeedService;
import za.ac.cput.service.UserService;

import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DevelopmentMeterSeedTest {
    @Autowired MeterSeedService seeder;
    @Autowired SmartMeterRepository meters;
    @Autowired ZoneRepository zones;
    @Autowired UserService users;
    @Autowired ApplicationContext context;

    @Test void disabledByDefault() {
        assertTrue(context.getBeansOfType(DevelopmentMeterSeed.class).isEmpty());
    }

    @Test void createsFiveUnassignedMetersAndCanBeRepeatedWithoutResettingState() {
        Zone zone = zones.save(new Zone("Seed district", "Seed area"));
        var inventory = seeder.seed(zone.getZoneId());
        assertEquals(5, inventory.size());
        for (int i = 0; i < 5; i++) {
            SmartMeter meter = inventory.get(i);
            assertEquals("CT-000100" + (i + 1), meter.getMeterNumber());
            assertEquals("DEV-PROPERTY-000100" + (i + 1), meter.getHouseId());
            assertEquals(zone.getZoneId(), meter.getZoneId());
            assertNull(meter.getUserId());
            assertEquals(MeterStatus.INACTIVE, meter.getStatus());
            assertNull(meter.getLastReadingAt());
            assertEquals(0, meter.getLastReadingKwh());
        }
        User resident = users.create(new User("9001015800111", "Seed Test", "seed@example.test",
                "Password123", zone.getZoneId(), new Address("1", "Test Road", "Test", "Cape Town", "7530")));
        SmartMeter claimed = inventory.getFirst();
        claimed.setUserId(resident.getUserId());
        claimed.setStatus(MeterStatus.ACTIVE);
        claimed.setLastReadingKwh(125);
        claimed.setLastReadingAt(LocalDateTime.of(2026, 1, 1, 9, 0));
        meters.saveAndFlush(claimed);
        long countBefore = meters.count();
        Zone anotherArea = zones.save(new Zone("Other district", "Other area"));
        var repeated = seeder.seed(anotherArea.getZoneId());
        assertEquals(countBefore, meters.count());
        assertEquals(claimed.getMeterId(), repeated.getFirst().getMeterId());
        assertEquals(resident.getUserId(), repeated.getFirst().getUserId());
        assertEquals(zone.getZoneId(), repeated.getFirst().getZoneId());
        assertEquals(125, repeated.getFirst().getLastReadingKwh());
        assertEquals(claimed.getLastReadingAt(), repeated.getFirst().getLastReadingAt());
    }

    @Test void rejectsMissingAreaWithoutCreatingMeters() {
        long count = meters.count();
        assertThrows(IllegalArgumentException.class, () -> seeder.seed(0));
        assertEquals(count, meters.count());
    }
}
