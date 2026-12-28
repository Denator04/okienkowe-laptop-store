package rest.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rest.dto.BranchResponse;
import rest.service.StoreService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StoreManagerController.class)
public class StoreManagerControllerTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    StoreService service;

    @Test
    void returnsAllBranches() throws Exception {
        when(service.getBranches()).thenReturn(List.of(
                new BranchResponse(1L, "Kraków", 8, 5, 3, 4.5),
                new BranchResponse(2L, "Poznań", 3, 0, 0, null)));
        mvc.perform(get("/api/storemanager"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Kraków"))
                .andExpect(jsonPath("$[1].ratingAverage").doesNotExist());
    }

    @Test
    void emptyListIsOk() throws Exception {
        when(service.getBranches()).thenReturn(List.of());
        mvc.perform(get("/api/storemanager"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
