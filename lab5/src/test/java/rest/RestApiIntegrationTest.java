package rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "store.database=memory")
@AutoConfigureMockMvc
public class RestApiIntegrationTest {
    @Autowired
    MockMvc mvc;

    @Test
    void fullScenario() throws Exception {
        mvc.perform(get("/api/storemanager"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThan(0)));

        String location = mvc.perform(post("/api/branch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Testowy\",\"maxCapacity\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");
        String id = location.substring(location.lastIndexOf('/') + 1);

        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":" + id + ",\"brand\":\"Dell\",\"model\":\"XPS\","
                                + "\"condition\":\"WORKING\",\"year\":2023,\"price\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":" + id + ",\"brand\":\"Dell\",\"model\":\"XPS\","
                                + "\"condition\":\"WORKING\",\"year\":2023,\"price\":4000}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":" + id + ",\"brand\":\"HP\",\"model\":\"ProBook\","
                                + "\"condition\":\"WORKING\",\"year\":2023,\"price\":2000}"))
                .andExpect(status().isConflict());

        mvc.perform(get("/api/branch/" + id + "/fill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fillPercent").value(100.0))
                .andExpect(jsonPath("$.full").value(true));

        mvc.perform(post("/api/rating").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":" + id + ",\"score\":9}"))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/branch/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/branch/" + id + "/laptop")).andExpect(status().isNotFound());
    }
}
