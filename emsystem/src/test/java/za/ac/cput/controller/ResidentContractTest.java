package za.ac.cput.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import za.ac.cput.service.ReadingService;

@WithMockUser(username = "9001015800001", roles = "RESIDENT")
class ResidentContractTest extends ApiTestSupport {
    @Autowired private ReadingService ingestion;
    @Autowired private EntityManager entityManager;

    @Test
    void emptyDashboardPreservesResponseFieldsAcrossBothAliases() throws Exception {
        resident(residentId);
        var result = mvc.perform(get("/api/resident/dashboard"))
                .andExpect(status().isOk()).andReturn();
        var dashboard = json.readTree(result.getResponse().getContentAsString());
        Set<String> fields = new HashSet<>();
        dashboard.fieldNames().forEachRemaining(fields::add);
        assertEquals(Set.of("meter", "meterRequests", "records", "readings", "totalKwh",
                "averageDailyKwh", "alerts", "activeAlerts", "weeklyAlerts"), fields);
        assertTrue(dashboard.get("meter").isNull());
        assertEquals(0, dashboard.get("totalKwh").doubleValue());
        assertEquals(0, dashboard.get("averageDailyKwh").doubleValue());
        for (String field : new String[]{"meterRequests", "records", "readings", "alerts"}) {
            assertTrue(dashboard.get(field).isArray());
            assertTrue(dashboard.get(field).isEmpty());
        }
        var legacy = mvc.perform(get("/resident/dashboard"))
                .andExpect(status().isOk()).andReturn();
        assertEquals(dashboard, json.readTree(legacy.getResponse().getContentAsString()));
    }

    @Test
    void repeatedAcknowledgmentKeepsOriginalTimestamp() throws Exception {
        resident(residentId);
        var device = meter(residentId);
        var baseline = LocalDate.now(ZoneId.of("Africa/Johannesburg"))
                .minusDays(3).atStartOfDay();
        ingestion.record(device.getMeterId(), 100, baseline);
        ingestion.record(device.getMeterId(), 180, baseline.plusDays(1));
        int alertId = alerts.findByUserIdOrderByTimestampDesc(residentId).getFirst().getAlertId();

        var first = mvc.perform(post("/api/resident/alerts/" + alertId + "/acknowledge").with(csrf()))
                .andExpect(status().isOk()).andReturn();
        var again = mvc.perform(post("/resident/alerts/" + alertId + "/acknowledge").with(csrf()))
                .andExpect(status().isOk()).andReturn();
        var acknowledged = json.readTree(first.getResponse().getContentAsString());
        assertTrue(acknowledged.get("acknowledged").booleanValue());
        assertEquals(acknowledged.get("acknowledgedAt"),
                json.readTree(again.getResponse().getContentAsString()).get("acknowledgedAt"));
    }

    @Test
    void profileAddressIsPersistedAlongWithContactDetails() throws Exception {
        resident(residentId);
        mvc.perform(put("/api/resident/profile").with(csrf())
                .contentType("application/json")
                .content(body(Map.of("name", "Updated Resident", "email", "updated@example.test",
                        "address", Map.of("streetNumber", "15", "streetName", "Main Road",
                                "suburb", "Bellville", "city", "Cape Town", "postalCode", "7530")))))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        var saved = userRepository.findById(residentId).orElseThrow();
        assertEquals("Updated Resident", saved.getName());
        assertEquals("updated@example.test", saved.getEmail());
        assertEquals("15", saved.getAddress().getStreetNumber());
        assertEquals("Main Road", saved.getAddress().getStreetName());
        assertEquals("RESIDENT", saved.getRole());
        assertEquals(zoneId, saved.getZoneId());
    }
}
