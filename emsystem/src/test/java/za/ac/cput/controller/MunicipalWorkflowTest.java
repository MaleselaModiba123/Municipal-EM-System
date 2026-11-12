package za.ac.cput.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import za.ac.cput.domain.*;
import za.ac.cput.repository.*;
import za.ac.cput.service.*;
import java.time.*;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MunicipalWorkflowTest extends ApiTestSupport {
    @Autowired MeterLinkService linkService;
    @Autowired MeterLinkRequestRepository links;
    @Autowired AuditEventRepository events;
    @Autowired ReadingService ingestion;
    @Autowired MunicipalService municipality;

    @Test @WithMockUser(username="officer", roles="ADMIN") void adminAndResidentApisAreSeparated() throws Exception {
        mvc.perform(get("/api/municipal/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/api/resident/dashboard")).andExpect(status().isForbidden());
        mvc.perform(get("/resident/dashboard")).andExpect(status().isForbidden());
    }
    @Test void anonymousAndResidentCannotEnterStaffApis() throws Exception {
        for (String path : new String[]{"/api/municipal/dashboard", "/api/municipal/meters", "/api/municipal/requests", "/api/municipal/audit"}) {
            mvc.perform(get(path)).andExpect(status().isUnauthorized());
            mvc.perform(get(path).with(user(residentId).roles("RESIDENT"))).andExpect(status().isForbidden());
        }
        mvc.perform(post("/api/municipal/requests/1/approve").with(user(residentId).roles("RESIDENT")).with(csrf())
            .contentType("application/json").content("{\"note\":\"spoof\"}")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void approvePendingRequestAssignsOnceAndAuditsActor() throws Exception {
        resident(residentId); var device = meter(null);
        var submitted = linkService.submit(residentId, device.getMeterNumber());
        assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
        assertEquals(MeterStatus.INACTIVE, meters.findById(device.getMeterId()).orElseThrow().getStatus());
        assertEquals(submitted.getRequestId(), linkService.submit(residentId, device.getMeterNumber()).getRequestId());
        mvc.perform(get("/api/municipal/requests?status=PENDING")).andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].meterNumber").value(device.getMeterNumber())).andExpect(jsonPath("$.items[0].password").doesNotExist());
        String endpoint = "/api/municipal/requests/" + submitted.getRequestId() + "/approve";
        mvc.perform(post(endpoint).contentType("application/json").content("{\"note\":\"Verified property\"}")).andExpect(status().isForbidden());
        mvc.perform(post(endpoint).with(csrf()).contentType("application/json").content("{\"note\":\"Verified property\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED")).andExpect(jsonPath("$.reviewedBy").value("officer"));
        assertEquals(residentId, meters.findById(device.getMeterId()).orElseThrow().getUserId());
        assertEquals(MeterStatus.ACTIVE, meters.findById(device.getMeterId()).orElseThrow().getStatus());
        assertTrue(links.findByPendingUserId(residentId).isEmpty());
        mvc.perform(post(endpoint).with(csrf()).contentType("application/json").content("{\"note\":\"Again\"}")).andExpect(status().isConflict());
        mvc.perform(get("/api/municipal/audit?action=METER_LINK_APPROVED&actor=officer")).andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1));
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void rejectionReleasesRequestReservationAndNeedsReason() throws Exception {
        resident(residentId); resident(otherId); var device = meter(null);
        var submitted = linkService.submit(residentId, device.getMeterNumber());
        assertThrows(IllegalStateException.class, () -> linkService.submit(otherId, device.getMeterNumber()));
        mvc.perform(post("/api/municipal/requests/" + submitted.getRequestId() + "/reject").with(csrf()).contentType("application/json").content("{\"note\":\" \"}"))
            .andExpect(status().isBadRequest());
        linkService.review(submitted.getRequestId(), false, "Property documentation did not match.");
        assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
        assertEquals(MeterLinkRequest.Status.PENDING, linkService.submit(otherId, device.getMeterNumber()).getStatus());
        mvc.perform(get("/api/resident/meter-requests").with(user(residentId).roles("RESIDENT")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].status").value("REJECTED"));
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void faultyMetersCannotBeAssignedOrIngestedAndFailedApprovalDoesNotCompleteRequest() throws Exception {
        resident(residentId); var device = meter(null); var submitted = linkService.submit(residentId, device.getMeterNumber());
        municipality.status(device.getMeterId(), MeterStatus.FAULTY, "Inspection required");
        assertThrows(IllegalStateException.class, () -> linkService.review(submitted.getRequestId(), true, "Try approval"));
        assertEquals(MeterLinkRequest.Status.PENDING, links.findById(submitted.getRequestId()).orElseThrow().getStatus());
        assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
        assertThrows(IllegalStateException.class, () -> ingestion.record(device.getMeterId(), 100, LocalDateTime.now(ZoneId.of("Africa/Johannesburg")).minusDays(1)));
        assertTrue(readings.findByMeterIdOrderByRecordedAtDesc(device.getMeterId()).isEmpty());
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void inventoryFilteringPaginationHistoryAndRetirementGuard() throws Exception {
        resident(residentId); var assigned = meter(residentId); meter(null);
        mvc.perform(get("/api/municipal/meters?assignment=unassigned&size=1")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/municipal/meters").param("q", assigned.getMeterNumber()).param("zoneId", String.valueOf(zoneId)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/municipal/meters/" + assigned.getMeterId())).andExpect(status().isOk()).andExpect(jsonPath("$.meter.ownerName").value("Test Resident"));
        mvc.perform(get("/api/municipal/meters?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/municipal/meters?assignment=invalid")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/municipal/meters/" + assigned.getMeterId() + "/status").with(csrf()).contentType("application/json").content("{\"status\":\"RETIRED\",\"reason\":\"Replacement\"}"))
            .andExpect(status().isConflict());
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void dashboardUsesMeasuredAreaConsumptionAndAcknowledgmentDoesNotResolveMunicipalAlerts() throws Exception {
        resident(residentId); var device = meter(residentId); meter(null);
        LocalDateTime at = LocalDate.now(ZoneId.of("Africa/Johannesburg")).minusDays(3).atStartOfDay();
        ingestion.record(device.getMeterId(), 100, at); ingestion.record(device.getMeterId(), 180, at.plusDays(1));
        var alert = alerts.findByUserIdOrderByTimestampDesc(residentId).getFirst();
        mvc.perform(post("/api/resident/alerts/" + alert.getAlertId() + "/acknowledge").with(user(residentId).roles("RESIDENT")).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/api/municipal/dashboard").param("startDate", at.toLocalDate().toString()).param("endDate", at.plusDays(1).toLocalDate().toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.totalKwh").value(80)).andExpect(jsonPath("$.activeAlerts").value(1)).andExpect(jsonPath("$.neverReadMeters").value(0));
        mvc.perform(post("/api/municipal/alerts/" + alert.getAlertId() + "/resolve").with(csrf()).contentType("application/json").content("{\"note\":\"Reviewed with resident\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.resolved").value(true)).andExpect(jsonPath("$.acknowledged").value(true));
        assertTrue(alerts.findById(alert.getAlertId()).orElseThrow().isResolved());
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void areaTotalsRemainHistoricalAfterMeterMoves() throws Exception {
        resident(residentId); var device = meter(residentId);
        LocalDateTime at = LocalDate.now(ZoneId.of("Africa/Johannesburg")).minusDays(3).atStartOfDay();
        ingestion.record(device.getMeterId(), 100, at); ingestion.record(device.getMeterId(), 120, at.plusDays(1));
        int originalArea = zoneId;
        var newArea = zones.save(new Zone("New district", "New area"));
        device.setUserId(null); device.setStatus(MeterStatus.INACTIVE); device.setZoneId(newArea.getZoneId()); meters.saveAndFlush(device);
        var overview = municipality.dashboard(at.toLocalDate(), at.plusDays(1).toLocalDate());
        @SuppressWarnings("unchecked") var summaries = (java.util.List<MunicipalService.AreaSummary>) overview.get("areas");
        assertEquals(20, summaries.stream().filter(a -> a.zoneId() == originalArea).findFirst().orElseThrow().totalKwh());
        assertEquals(0, summaries.stream().filter(a -> a.zoneId() == newArea.getZoneId()).findFirst().orElseThrow().totalKwh());
    }
    @Test @WithMockUser(username="officer", roles="ADMIN") void auditContainsNoCredentialsAndHasNoMutationEndpoint() throws Exception {
        resident(residentId);
        var result = mvc.perform(get("/api/municipal/audit")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertFalse(result.contains("Password123")); assertFalse(result.contains("$2a$"));
        mvc.perform(delete("/api/municipal/audit").with(csrf())).andExpect(status().isMethodNotAllowed());
    }
    @Test @org.springframework.transaction.annotation.Transactional(propagation = org.springframework.transaction.annotation.Propagation.NOT_SUPPORTED)
    void pendingRequestRejectsCompetingRegistrationWithoutLeavingAnAccount() throws Exception {
        var existingEventIds = events.findAll().stream().map(AuditEvent::getEventId).collect(java.util.stream.Collectors.toSet());
        resident(residentId); var device = meter(null);
        try {
            linkService.submit(residentId, device.getMeterNumber());
            var payload = Map.of("userId", otherId, "name", "Other Resident", "email", "other@example.test", "password", "Password123", "zoneId", zoneId,
                "address", Map.of("streetNumber", "12", "streetName", "Long Street", "suburb", "Bellville", "city", "Cape Town", "postalCode", "7530"));
            mvc.perform(post("/users/register").param("meterNumber", device.getMeterNumber()).with(csrf()).contentType("application/json").content(body(payload)))
                .andExpect(status().isConflict());
            assertFalse(userRepository.existsById(otherId), "Rejected registration must roll back the account insert.");
            assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
        } finally {
            links.deleteAll(links.findByUserIdOrderByRequestedAtDesc(residentId));
            meters.deleteById(device.getMeterId()); userRepository.deleteById(residentId);
            zones.deleteById(zoneId);
            events.deleteAll(events.findAll().stream().filter(e -> !existingEventIds.contains(e.getEventId())).toList());
        }
    }
}
