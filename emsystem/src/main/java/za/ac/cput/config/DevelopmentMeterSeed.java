package za.ac.cput.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import za.ac.cput.service.MeterSeedService;

/** Opt-in only: enabling this is an explicit request to add synthetic local inventory. */
@Component
@ConditionalOnProperty(name = "app.seed-meters.enabled", havingValue = "true")
public class DevelopmentMeterSeed implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DevelopmentMeterSeed.class);
    private final MeterSeedService seeder;
    private final int zoneId;

    public DevelopmentMeterSeed(MeterSeedService seeder, @Value("${app.seed-meters.zone-id:0}") int zoneId) {
        this.seeder = seeder;
        this.zoneId = zoneId;
    }

    @Override
    public void run(ApplicationArguments args) {
        seeder.seed(zoneId).forEach(meter -> log.info("Development meter {}: area {}, {}",
                meter.getMeterNumber(), meter.getZoneId(), meter.isAssigned() ? "assigned (preserved)" : "unassigned"));
    }
}
