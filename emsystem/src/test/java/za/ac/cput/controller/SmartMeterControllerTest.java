package za.ac.cput.controller;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class SmartMeterControllerTest extends ApiTestSupport {
    @Test @WithMockUser(roles="ADMIN") void provisionReadUpdateDelete() throws Exception {
        var device = meter(null);
        assertEquals(za.ac.cput.domain.MeterStatus.INACTIVE, device.getStatus());
        mvc.perform(get("/meters/read/"+device.getMeterId())).andExpect(status().isOk());
        device.setHouseId("Updated property");
        mvc.perform(put("/meters/update/"+device.getMeterId()).with(csrf()).contentType("application/json").content(body(device))).andExpect(status().isOk());
        mvc.perform(delete("/meters/delete/"+device.getMeterId()).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/meters/read/"+device.getMeterId())).andExpect(status().isNotFound());
    }
    @Test @WithMockUser(roles="ADMIN") void assignmentAndRelease() throws Exception {
        resident(residentId); var device=meter(null);
        mvc.perform(post("/meters/assign/"+device.getMeterId()).param("userId",residentId).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(residentId)).andExpect(jsonPath("$.status").value("ACTIVE"));
        mvc.perform(delete("/meters/delete/"+device.getMeterId()).with(csrf())).andExpect(status().isConflict());
        mvc.perform(post("/meters/unassign/"+device.getMeterId()).with(csrf())).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("INACTIVE"));
        assertNull(meters.findById(device.getMeterId()).orElseThrow().getUserId());
    }
    @Test @WithMockUser(roles="RESIDENT") void residentCannotSubmitReadings() throws Exception {
        mvc.perform(post("/admin/readings").with(csrf()).contentType("application/json").content("{}")).andExpect(status().isForbidden());
        mvc.perform(get("/meters/getAll")).andExpect(status().isForbidden());
    }
}
