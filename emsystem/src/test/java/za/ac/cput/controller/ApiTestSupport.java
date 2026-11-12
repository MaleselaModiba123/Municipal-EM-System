package za.ac.cput.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import za.ac.cput.service.UserService;

@SpringBootTest @AutoConfigureMockMvc @Transactional
abstract class ApiTestSupport {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserService users;
    @Autowired UserRepository userRepository;
    @Autowired ZoneRepository zones;
    @Autowired SmartMeterRepository meters;
    @Autowired UsageRecordRepository usage;
    @Autowired AlertRepository alerts;
    @Autowired MeterReadingRepository readings;
    int zoneId;
    final String residentId = "9001015800001";
    final String otherId = "9001015800002";
    @BeforeEach void fixtures() {
        zoneId = zones.save(new Zone("Test District", "Test Area")).getZoneId();
    }
    User resident(String id) {
        return users.create(new User(id, "Test Resident", id + "@example.test", "Password123", zoneId,
            new Address("12", "Long Street", "Bellville", "Cape Town", "7530")));
    }
    SmartMeter meter(String userId) {
        return meters.save(new SmartMeter("CT-TEST-" + java.util.UUID.randomUUID().toString().toUpperCase(java.util.Locale.ROOT), zoneId, java.util.UUID.randomUUID().toString(), userId));
    }
    String body(Object object) throws Exception { return json.writeValueAsString(object); }
}
