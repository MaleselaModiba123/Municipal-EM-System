package za.ac.cput.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import za.ac.cput.domain.*;
import za.ac.cput.service.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

@WithMockUser(roles="ADMIN")
class MeterLifecycleTest extends ApiTestSupport {
    @Autowired SmartMeterService service;
    @Autowired MunicipalService municipality;
    @Autowired ReadingService ingestion;
    @Autowired MeterLinkService links;

    @Test void provisioningAssignmentReleaseAndReassignmentPreserveHistory() {
        resident(residentId);
        var device = service.create(new SmartMeter("CT-LIFECYCLE", zoneId, "Lifecycle property", null));
        assertEquals(MeterStatus.INACTIVE, device.getStatus());
        assertThrows(IllegalStateException.class, () -> ingestion.record(device.getMeterId(), 100, LocalDateTime.now().minusDays(4)));
        service.assignToUser(device.getMeterId(), residentId);
        assertEquals(MeterStatus.ACTIVE, device.getStatus());
        ingestion.record(device.getMeterId(), 100, LocalDateTime.now().minusDays(4));
        int version = device.getAssignmentVersion();
        service.unassign(device.getMeterId());
        assertEquals(MeterStatus.INACTIVE, device.getStatus());
        assertEquals(1, readings.findByMeterIdOrderByRecordedAtDesc(device.getMeterId()).size());
        service.unassign(device.getMeterId());
        assertEquals(version + 1, device.getAssignmentVersion());
        service.assignToUser(device.getMeterId(), residentId);
        ingestion.record(device.getMeterId(), 180, LocalDateTime.now().minusDays(2));
        assertTrue(usage.findByMeterId(device.getMeterId()).isEmpty(), "Reassignment must establish a new baseline.");
    }

    @Test void statusControlsCannotBypassAssignmentAndOperationalBlocksSurviveRelease() {
        resident(residentId); var device = meter(null);
        assertThrows(IllegalStateException.class, () -> municipality.status(device.getMeterId(), MeterStatus.ACTIVE, "Try activation"));
        service.assignToUser(device.getMeterId(), residentId);
        assertThrows(IllegalStateException.class, () -> municipality.status(device.getMeterId(), MeterStatus.INACTIVE, "Try deactivation"));
        municipality.status(device.getMeterId(), MeterStatus.FAULTY, "Needs repair");
        service.unassign(device.getMeterId());
        assertEquals(MeterStatus.FAULTY, device.getStatus());
        assertThrows(IllegalStateException.class, () -> service.assignToUser(device.getMeterId(), residentId));
        municipality.status(device.getMeterId(), MeterStatus.INACTIVE, "Repair complete");
        municipality.status(device.getMeterId(), MeterStatus.RETIRED, "End of life");
        assertThrows(IllegalStateException.class, () -> links.submit(residentId, device.getMeterNumber()));
        assertThrows(IllegalStateException.class, () -> service.assignToUser(device.getMeterId(), residentId));
    }

    @Test void rejectedRequestLeavesMeterInactive() {
        resident(residentId); var device = meter(null);
        var request = links.submit(residentId, device.getMeterNumber());
        assertEquals(MeterStatus.INACTIVE, device.getStatus());
        links.review(request.getRequestId(), false, "Property could not be verified");
        assertEquals(MeterStatus.INACTIVE, device.getStatus());
        assertNull(device.getUserId());
    }
}
