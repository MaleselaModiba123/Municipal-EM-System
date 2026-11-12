package za.ac.cput.controller;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class UserControllerTest extends ApiTestSupport {
    @Test void anonymousCannotReadUsers() throws Exception { mvc.perform(get("/users/getAll")).andExpect(status().isUnauthorized()); }
    @Test @WithMockUser(roles="RESIDENT") void residentCannotReadOtherAccount() throws Exception {
        resident(otherId); mvc.perform(get("/users/read/"+otherId)).andExpect(status().isForbidden());
    }
    @Test @WithMockUser(roles="ADMIN") void passwordNeverReturned() throws Exception {
        resident(residentId); mvc.perform(get("/users/read/"+residentId)).andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.registeredAt").exists());
        mvc.perform(get("/users/read/0000000000000")).andExpect(status().isNotFound());
    }
    @Test void loginAndCsrfRequired() throws Exception {
        resident(residentId);
        String credentials = "{\"userId\":\""+residentId+"\",\"password\":\"Password123\"}";
        mvc.perform(post("/users/login").contentType("application/json").content(credentials)).andExpect(status().isForbidden());
        mvc.perform(post("/users/login").with(csrf()).contentType("application/json").content(credentials)).andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/users/login").with(csrf()).contentType("application/json").content(credentials.replace("Password123", "WrongPassword1"))).andExpect(status().isUnauthorized());
    }
    @Test void invalidRegistrationRejected() throws Exception {
        mvc.perform(post("/users/register?meterNumber=MISSING").with(csrf()).contentType("application/json").content("{\"userId\":\"12345\"}")).andExpect(status().isBadRequest());
    }
}
