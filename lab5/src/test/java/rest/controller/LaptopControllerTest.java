package rest.controller;

import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import model.LaptopCondition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rest.dto.LaptopPatchRequest;
import rest.dto.LaptopRequest;
import rest.dto.LaptopResponse;
import rest.service.StoreService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LaptopController.class)
public class LaptopControllerTest {
    static final LaptopResponse LAPTOP = new LaptopResponse(7L, 1L, "Kraków", "Dell", "XPS 13",
            LaptopCondition.WORKING, 2023, 5000, 16, "i7", 100, "D1");
    static final String BODY = """
            {"branchId":1,"brand":"Dell","model":"XPS 13","condition":"WORKING","year":2023,"price":5000}""";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    StoreService service;

    @Test
    void postCreatesLaptop() throws Exception {
        when(service.addLaptop(any(LaptopRequest.class))).thenReturn(LAPTOP);
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/laptop/7"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.condition").value("WORKING"));
    }

    @Test
    void postNegativePriceReturns400() throws Exception {
        when(service.addLaptop(any())).thenThrow(new InvalidPriceException("Cena musi być dodatnia"));
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cena musi być dodatnia"))
                .andExpect(jsonPath("$.error").value("InvalidPriceException"));
    }

    @Test
    void postToFullBranchReturns409() throws Exception {
        when(service.addLaptop(any())).thenThrow(new BranchFullException("pełny"));
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void postToMissingBranchReturns404() throws Exception {
        when(service.addLaptop(any())).thenThrow(new BranchNotFoundException("brak"));
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void postInvalidJsonReturns400() throws Exception {
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON).content("{zle"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("HttpMessageNotReadableException"));
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("WORKING", "NOWY")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/laptop").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Brak treści żądania (JSON)"));
    }

    @Test
    void getReturnsLaptop() throws Exception {
        when(service.getLaptop(7)).thenReturn(LAPTOP);
        mvc.perform(get("/api/laptop/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.model").value("XPS 13"))
                .andExpect(jsonPath("$.branchName").value("Kraków"));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.getLaptop(99)).thenThrow(new LaptopNotFoundException("Nie ma laptopa o id 99"));
        mvc.perform(get("/api/laptop/99"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Nie ma laptopa o id 99"));
    }

    @Test
    void getWithTextIdReturns400() throws Exception {
        mvc.perform(get("/api/laptop/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Niepoprawna wartość parametru id: abc"));
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/laptop/7")).andExpect(status().isNoContent());
        verify(service).removeLaptop(7);
    }

    @Test
    void deleteMissingReturns404() throws Exception {
        doThrow(new LaptopNotFoundException("brak")).when(service).removeLaptop(99);
        mvc.perform(delete("/api/laptop/99")).andExpect(status().isNotFound());
    }

    @Test
    void patchChangesPrice() throws Exception {
        when(service.updateLaptop(7, new LaptopPatchRequest(4500.0, null))).thenReturn(LAPTOP);
        mvc.perform(patch("/api/laptop/7").contentType(MediaType.APPLICATION_JSON).content("{\"price\":4500}"))
                .andExpect(status().isOk());
        verify(service).updateLaptop(7, new LaptopPatchRequest(4500.0, null));
    }

    @Test
    void reserveUnavailableReturns409() throws Exception {
        when(service.reserveLaptop(7)).thenThrow(new LaptopNotAvailableException("zajęty"));
        mvc.perform(post("/api/laptop/7/reserve")).andExpect(status().isConflict());
    }

    @Test
    void unexpectedErrorReturnsProblemDetail() throws Exception {
        when(service.getLaptop(1)).thenThrow(new IllegalStateException("x"));
        mvc.perform(get("/api/laptop/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Wewnętrzny błąd serwera"));
    }
}
