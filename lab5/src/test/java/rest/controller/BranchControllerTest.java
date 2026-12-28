package rest.controller;

import exceptions.BranchNotFoundException;
import exceptions.DatabaseException;
import exceptions.DuplicateBranchException;
import exceptions.InvalidDataException;
import model.ConditionStat;
import model.LaptopCondition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rest.dto.BranchRequest;
import rest.dto.BranchResponse;
import rest.dto.FillResponse;
import rest.dto.LaptopResponse;
import rest.service.StoreService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BranchController.class)
public class BranchControllerTest {
    static final BranchResponse BRANCH = new BranchResponse(3L, "Łódź", 5, 2, 1, 4.0);

    @Autowired
    MockMvc mvc;

    @MockitoBean
    StoreService service;

    @Test
    void postCreatesBranch() throws Exception {
        when(service.addBranch(new BranchRequest("Łódź", 5))).thenReturn(BRANCH);
        mvc.perform(post("/api/branch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Łódź\",\"maxCapacity\":5}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/branch/3"))
                .andExpect(jsonPath("$.name").value("Łódź"));
    }

    @Test
    void postDuplicateReturns409() throws Exception {
        when(service.addBranch(new BranchRequest("Kraków", 5))).thenThrow(new DuplicateBranchException("już jest"));
        mvc.perform(post("/api/branch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kraków\",\"maxCapacity\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void postInvalidCapacityReturns400() throws Exception {
        when(service.addBranch(new BranchRequest("X", 0))).thenThrow(new InvalidDataException("zła pojemność"));
        mvc.perform(post("/api/branch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"X\",\"maxCapacity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("zła pojemność"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/branch/3")).andExpect(status().isNoContent());
        verify(service).removeBranch(3);
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new BranchNotFoundException("brak")).when(service).removeBranch(99);
        mvc.perform(delete("/api/branch/99")).andExpect(status().isNotFound());
    }

    @Test
    void getBranch() throws Exception {
        when(service.getBranch(3)).thenReturn(BRANCH);
        mvc.perform(get("/api/branch/3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingAverage").value(4.0));
    }

    @Test
    void getLaptopsPassesFilters() throws Exception {
        when(service.getLaptops(3, "dell", LaptopCondition.WORKING, true)).thenReturn(List.of(
                new LaptopResponse(7L, 3L, "Łódź", "Dell", "XPS", LaptopCondition.WORKING, 2023, 5000, 16, "i7", 100, "D1")));
        mvc.perform(get("/api/branch/3/laptop").param("q", "dell").param("condition", "WORKING").param("sort", "price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].brand").value("Dell"));
    }

    @Test
    void getLaptopsOfMissingBranchReturns404() throws Exception {
        when(service.getLaptops(99, null, null, false)).thenThrow(new BranchNotFoundException("brak"));
        mvc.perform(get("/api/branch/99/laptop")).andExpect(status().isNotFound());
    }

    @Test
    void getLaptopsWithWrongConditionReturns400() throws Exception {
        mvc.perform(get("/api/branch/3/laptop").param("condition", "NOWY"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFill() throws Exception {
        when(service.fill(3)).thenReturn(new FillResponse(3L, "Łódź", 2, 5, 3, 40.0, false));
        mvc.perform(get("/api/branch/3/fill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fillPercent").value(40.0))
                .andExpect(jsonPath("$.freeSlots").value(3))
                .andExpect(jsonPath("$.full").value(false));
    }

    @Test
    void getFillOfMissingBranchReturns404() throws Exception {
        when(service.fill(99)).thenThrow(new BranchNotFoundException("brak"));
        mvc.perform(get("/api/branch/99/fill")).andExpect(status().isNotFound());
    }

    @Test
    void getBranchCsv() throws Exception {
        when(service.branchCsv(3)).thenReturn("marka,model\r\nDell,XPS\r\n");
        mvc.perform(get("/api/branch/3/csv"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(header().string("Content-Disposition", containsString("oddzial-3.csv")))
                .andExpect(content().string(containsString("Dell,XPS")));
    }

    @Test
    void getAllBranchesCsv() throws Exception {
        when(service.allBranchesCsv()).thenReturn("id,oddzial\r\n3,Łódź\r\n");
        mvc.perform(get("/api/branch/csv"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"))
                .andExpect(content().string(containsString("3,Łódź")));
    }

    @Test
    void getCsvOfMissingBranchReturns404() throws Exception {
        when(service.branchCsv(99)).thenThrow(new BranchNotFoundException("brak"));
        mvc.perform(get("/api/branch/99/csv")).andExpect(status().isNotFound());
    }

    @Test
    void getStats() throws Exception {
        when(service.conditionStats(3)).thenReturn(List.of(new ConditionStat(LaptopCondition.WORKING, 2, 1500)));
        mvc.perform(get("/api/branch/3/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].condition").value("WORKING"))
                .andExpect(jsonPath("$[0].count").value(2));
    }

    @Test
    void databaseErrorReturns503() throws Exception {
        when(service.getBranch(3)).thenThrow(new DatabaseException("baza", new RuntimeException()));
        mvc.perform(get("/api/branch/3")).andExpect(status().isServiceUnavailable());
    }
}
