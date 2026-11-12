package za.ac.cput.controller;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class ZoneControllerTest extends ApiTestSupport {
    @Test void areasArePublic() throws Exception { mvc.perform(get("/zones/getAll")).andExpect(status().isOk()); }
    @Test @WithMockUser(roles="ADMIN") void adminCanManageAreas() throws Exception {
        String result = mvc.perform(post("/zones/create").with(csrf()).contentType("application/json")
            .content("{\"district\":\"Northern\",\"area\":\"New Area\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        int id = json.readTree(result).get("zoneId").asInt();
        mvc.perform(put("/zones/update/"+id).with(csrf()).contentType("application/json").content("{\"district\":\"Northern\",\"area\":\"Updated\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.area").value("Updated"));
        mvc.perform(delete("/zones/delete/"+id).with(csrf())).andExpect(status().isOk());
        mvc.perform(get("/zones/read/"+id)).andExpect(status().isNotFound());
    }
    @Test @WithMockUser(roles="RESIDENT") void residentCannotProvisionAreas() throws Exception {
        mvc.perform(post("/zones/create").with(csrf()).contentType("application/json").content("{}")).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="ADMIN") void invalidAreaRejected() throws Exception {
        mvc.perform(post("/zones/create").with(csrf()).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
    }
}
