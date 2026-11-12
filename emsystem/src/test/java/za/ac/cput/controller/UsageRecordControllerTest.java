package za.ac.cput.controller;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import za.ac.cput.domain.*;
import java.time.LocalDate;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class UsageRecordControllerTest extends ApiTestSupport {
    @Test @WithMockUser(roles="ADMIN") void usageUsesThirteenDigitIdAndWeightedDailyAverage() throws Exception {
        resident(residentId); var device=meter(residentId);
        UsageRecord first=new UsageRecord(residentId,device.getMeterId(),new DateRange(LocalDate.of(2026,1,1),LocalDate.of(2026,1,1)),10);
        UsageRecord second=new UsageRecord(residentId,device.getMeterId(),new DateRange(LocalDate.of(2026,1,2),LocalDate.of(2026,1,10)),180);
        for(var record: java.util.List.of(first,second)) mvc.perform(post("/usage/create").with(csrf()).contentType("application/json").content(body(record))).andExpect(status().isOk());
        mvc.perform(get("/usage/user/"+residentId+"/total")).andExpect(status().isOk()).andExpect(content().string("190.0"));
        mvc.perform(get("/usage/user/"+residentId+"/average")).andExpect(status().isOk()).andExpect(content().string("19.0"));
        mvc.perform(post("/usage/create").with(csrf()).contentType("application/json").content(body(first))).andExpect(status().isConflict());
    }
    @Test @WithMockUser(roles="ADMIN") void invalidDatesAndMissingMeterRejected() throws Exception {
        String invalid="{\"userId\":\""+residentId+"\",\"meterId\":999999,\"period\":{\"startDate\":\"2026-02-02\",\"endDate\":\"2026-01-01\"},\"usageKwh\":5}";
        mvc.perform(post("/usage/create").with(csrf()).contentType("application/json").content(invalid)).andExpect(status().isBadRequest());
        mvc.perform(get("/usage/user/"+residentId+"/period?startDate=2026-02-02&endDate=2026-01-01")).andExpect(status().isBadRequest());
    }
}
