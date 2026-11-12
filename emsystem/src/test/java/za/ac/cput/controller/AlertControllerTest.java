package za.ac.cput.controller;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class AlertControllerTest extends ApiTestSupport {
    @Test @WithMockUser(roles="ADMIN") void timestampsCreatedAndUpdatesValidated() throws Exception {
        resident(residentId);
        String result=mvc.perform(post("/alerts/create").with(csrf()).contentType("application/json").content("{\"type\":\"TEST\",\"message\":\"Test notification\",\"userId\":\"9001015800001\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.timestamp").exists()).andReturn().getResponse().getContentAsString();
        int id=json.readTree(result).get("alertId").asInt();
        mvc.perform(put("/alerts/update/"+id).with(csrf()).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
        mvc.perform(delete("/alerts/delete/"+id).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/alerts/read/"+id)).andExpect(status().isNotFound());
    }
}
