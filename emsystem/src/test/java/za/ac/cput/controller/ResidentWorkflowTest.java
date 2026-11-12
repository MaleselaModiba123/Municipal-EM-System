package za.ac.cput.controller;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import za.ac.cput.domain.*;
import za.ac.cput.service.ReadingService;
import za.ac.cput.service.SmartMeterService;
import java.time.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ResidentWorkflowTest extends ApiTestSupport {
    @Autowired za.ac.cput.repository.MeterLinkRequestRepository links;
    @Autowired ReadingService ingestion;
    @Autowired SmartMeterService meterService;
    private LocalDateTime at(int daysAgo) {
        return LocalDate.now(ZoneId.of("Africa/Johannesburg")).minusDays(daysAgo).atStartOfDay();
    }
    private String registration(String id) throws Exception {
        return body(Map.of("userId", id, "name", "New Resident", "email", id+"@example.test",
            "password", "Password123", "zoneId", zoneId, "address",
            Map.of("streetNumber", "12", "streetName", "Long Street", "suburb", "Bellville", "city", "Cape Town", "postalCode", "7530"), "role", "ADMIN"));
    }
    @Test void registerMonitorAcknowledgeLogoutAndIsolateAccounts() throws Exception {
        var device = meter(null);
        var registration = mvc.perform(post("/users/register").param("meterNumber",device.getMeterNumber()).with(csrf())
            .contentType("application/json").content(registration(residentId)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("RESIDENT"))
            .andExpect(jsonPath("$.password").doesNotExist()).andReturn();
        MockHttpSession session = (MockHttpSession)registration.getRequest().getSession(false);
        mvc.perform(get("/auth/me").session(session)).andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(residentId));
        assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
        Long requestId = links.findByPendingUserId(residentId).orElseThrow().getRequestId();
        mvc.perform(post("/api/municipal/requests/" + requestId + "/approve").with(user("municipal-officer").roles("ADMIN")).with(csrf())
            .contentType("application/json").content(body(Map.of("note", "Property entitlement verified."))))
            .andExpect(status().isOk());
        ingestion.record(device.getMeterId(),100,at(3));
        ingestion.record(device.getMeterId(),120,at(2));
        ingestion.record(device.getMeterId(),170,at(1));
        mvc.perform(get("/resident/dashboard").session(session)).andExpect(status().isOk())
            .andExpect(jsonPath("$.totalKwh").value(70)).andExpect(jsonPath("$.averageDailyKwh").value(35))
            .andExpect(jsonPath("$.readings.length()").value(3)).andExpect(jsonPath("$.activeAlerts").value(1));
        var alert = alerts.findByUserIdOrderByTimestampDesc(residentId).getFirst();
        resident(otherId);
        mvc.perform(get("/resident/dashboard").with(user(otherId).roles("RESIDENT")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.records").isEmpty()).andExpect(jsonPath("$.alerts").isEmpty());
        mvc.perform(post("/resident/alerts/"+alert.getAlertId()+"/acknowledge").with(user(otherId).roles("RESIDENT")).with(csrf()))
            .andExpect(status().isNotFound());
        mvc.perform(post("/resident/alerts/"+alert.getAlertId()+"/acknowledge").session(session).with(csrf()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.acknowledged").value(true));
        mvc.perform(get("/resident/dashboard").session(session)).andExpect(jsonPath("$.activeAlerts").value(0));
        mvc.perform(post("/auth/logout").session(session).with(csrf())).andExpect(status().isOk());
        assertTrue(session.isInvalid());
        mvc.perform(get("/resident/dashboard")).andExpect(status().isUnauthorized());
    }
    @Test void realCsrfTokenAndSessionLogin() throws Exception {
        resident(residentId);
        var tokenResult = mvc.perform(get("/auth/csrf")).andExpect(status().isOk()).andReturn();
        var token = json.readTree(tokenResult.getResponse().getContentAsString());
        MockHttpSession session=(MockHttpSession) tokenResult.getRequest().getSession(false);
        String before = session.getId();
        mvc.perform(post("/users/login").session(session).header(token.get("headerName").asText(), token.get("token").asText())
            .contentType("application/json").content(body(Map.of("userId",residentId,"password","Password123"))))
            .andExpect(status().isOk());
        assertNotEquals(before, session.getId(), "Login must rotate the session ID");
        mvc.perform(get("/auth/me").session(session)).andExpect(status().isOk());
    }
    @Test void registrationCannotInventOrStealAMeter() throws Exception {
        mvc.perform(post("/users/register?meterNumber=UNKNOWN").with(csrf()).contentType("application/json").content(registration(residentId)))
            .andExpect(status().isBadRequest());
        assertFalse(userRepository.existsById(residentId));
        resident(otherId); var device=meter(otherId);
        mvc.perform(post("/users/register").param("meterNumber",device.getMeterNumber()).with(csrf()).contentType("application/json").content(registration(residentId)))
            .andExpect(status().isConflict());
        assertFalse(userRepository.existsById(residentId));
    }
    @Test void readingsAreAtomicAndRejectDuplicatesDecreasesAndFutureDates() {
        resident(residentId); var device=meter(residentId);
        ingestion.record(device.getMeterId(),100,at(3));
        assertThrows(IllegalStateException.class,()->ingestion.record(device.getMeterId(),101,at(3).plusHours(1)));
        assertThrows(IllegalArgumentException.class,()->ingestion.record(device.getMeterId(),99,at(2)));
        assertThrows(IllegalArgumentException.class,()->ingestion.record(device.getMeterId(),Double.NaN,at(2)));
        assertThrows(IllegalArgumentException.class,()->ingestion.record(device.getMeterId(),120,at(-2)));
        assertEquals(1,readings.findByMeterIdOrderByRecordedAtDesc(device.getMeterId()).size());
        assertEquals(0,usage.findByUserId(residentId).size());
        assertEquals(100,meters.findById(device.getMeterId()).orElseThrow().getLastReadingKwh());
    }
    @Test void reassignmentStartsFreshBaselineEvenForSameResident() {
        resident(residentId); var device=meter(residentId);
        ingestion.record(device.getMeterId(),100,at(4));
        meterService.unassign(device.getMeterId()); meterService.assignToUser(device.getMeterId(),residentId);
        ingestion.record(device.getMeterId(),200,at(2));
        assertTrue(usage.findByUserId(residentId).isEmpty());
        ingestion.record(device.getMeterId(),220,at(1));
        assertEquals(20,usage.findByUserId(residentId).getFirst().getUsageKwh());
    }
    @Test @WithMockUser(username="9001015800001",roles="RESIDENT") void profileCannotChangeIdentityRoleOrArea() throws Exception {
        resident(residentId);
        mvc.perform(put("/resident/profile").with(csrf()).contentType("application/json").content(body(Map.of(
            "name","Updated", "email","updated@example.test", "role","ADMIN", "zoneId",99999,"userId",otherId,
            "address",Map.of("streetNumber","15","streetName","Main Road","suburb","Bellville","city","Cape Town","postalCode","7530")))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("RESIDENT"))
            .andExpect(jsonPath("$.userId").value(residentId)).andExpect(jsonPath("$.zoneId").value(zoneId));
        mvc.perform(put("/resident/profile").with(csrf()).contentType("application/json").content("{\"name\":\"x\",\"email\":\"invalid\"}"))
            .andExpect(status().isBadRequest());
    }
    @Test @WithMockUser(username="9001015800001",roles="RESIDENT") void dateFiltersAndClaimEnforceRules() throws Exception {
        resident(residentId); var first=meter(residentId); var second=meter(null);
        ingestion.record(first.getMeterId(),100,at(3)); ingestion.record(first.getMeterId(),120,at(1));
        mvc.perform(get("/resident/dashboard").param("startDate",at(2).toLocalDate().toString()).param("endDate",at(1).toLocalDate().toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalKwh").value(20)).andExpect(jsonPath("$.averageDailyKwh").value(10));
        mvc.perform(get("/resident/dashboard").param("startDate",at(1).toLocalDate().toString()))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/resident/meter").with(csrf()).contentType("application/json").content(body(Map.of("meterNumber", second.getMeterNumber()))))
            .andExpect(status().isConflict());
    }
}
