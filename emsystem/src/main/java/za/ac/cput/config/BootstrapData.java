package za.ac.cput.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import za.ac.cput.service.*;
import java.time.*;
import java.util.Arrays;

@Component
@ConditionalOnProperty(name = "app.bootstrap.enabled", havingValue = "true")
public class BootstrapData implements ApplicationRunner {
    private final Environment environment;
    private final UserRepository users;
    private final ZoneRepository zones;
    private final SmartMeterRepository meters;
    private final UserService userService;
    private final ReadingService readings;
    private final AuditService audit;
    public BootstrapData(Environment environment, UserRepository users, ZoneRepository zones,
                         SmartMeterRepository meters, UserService userService, ReadingService readings, AuditService audit) {
        this.environment = environment; this.users = users; this.zones = zones;
        this.meters = meters; this.userService = userService; this.readings = readings; this.audit = audit;
    }
    @Override @Transactional
    public void run(ApplicationArguments args) {
        String id = environment.getRequiredProperty("app.bootstrap.id");
        String password = environment.getRequiredProperty("app.bootstrap.password");
        String email = environment.getRequiredProperty("app.bootstrap.email");
        if (!za.ac.cput.util.Helper.isValidUserId(id) || !za.ac.cput.util.Helper.isValidPassword(password)
                || !za.ac.cput.util.Helper.isValidEmail(email))
            throw new IllegalStateException("Set valid bootstrap administrator ID, password and email.");
        boolean demo = Arrays.asList(environment.getActiveProfiles()).contains("demo");
        Zone zone = zones.findAll().stream().findFirst().orElseGet(() -> zones.save(new Zone("Cape Town", "Bellville")));
        if (!users.existsById(id)) {
            User admin = new User(id, "Municipal Administrator", email, password, zone.getZoneId(), null);
            userService.create(admin); admin.setRole("ADMIN"); users.save(admin);
            audit.record("STAFF_ACCOUNT_BOOTSTRAPPED", "USER", id, "Administrator created by explicitly enabled bootstrap.");
        }
        if (demo && !users.existsById("9001015800001")) {
            User resident = new User("9001015800001", "Demo Resident", "resident@example.test", "DemoResident123!", zone.getZoneId(),
                    new Address("12", "Long Street", "Bellville", "Cape Town", "7530"));
            userService.create(resident);
            SmartMeter meter = meters.save(new SmartMeter("CT-DEMO-001", zone.getZoneId(), "12 Long Street, Bellville", resident.getUserId()));
            LocalDateTime today = LocalDate.now(ZoneId.of("Africa/Johannesburg")).atTime(9, 0);
            readings.record(meter.getMeterId(), 1000, today.minusDays(4));
            readings.record(meter.getMeterId(), 1020, today.minusDays(3));
            readings.record(meter.getMeterId(), 1045, today.minusDays(2));
            readings.record(meter.getMeterId(), 1100, today.minusDays(1));
            meters.save(new SmartMeter("CT-DEMO-002", zone.getZoneId(), "14 Long Street, Bellville", null));
        }
    }
}
