package za.ac.cput.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import za.ac.cput.service.DevelopmentAccountSeedService;

@Component
@ConditionalOnProperty(name = "app.seed-accounts.enabled", havingValue = "true")
public class DevelopmentAccountSeed implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DevelopmentAccountSeed.class);
    private final DevelopmentAccountSeedService seeder;
    private final int zoneId;
    public DevelopmentAccountSeed(DevelopmentAccountSeedService seeder, @Value("${app.seed-accounts.zone-id:0}") int zoneId) {
        this.seeder = seeder; this.zoneId = zoneId;
    }
    @Override public void run(ApplicationArguments args) {
        seeder.seed(zoneId).forEach(result -> log.info("Test account {}: role {}, {}, state {}",
            result.userId(), result.role(), result.created() ? "created" : "preserved", result.state()));
    }
}
