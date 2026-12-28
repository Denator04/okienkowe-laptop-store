package rest.controller;

import exceptions.BranchNotFoundException;
import exceptions.InvalidDataException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rest.dto.RatingRequest;
import rest.dto.RatingResponse;
import rest.service.StoreService;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RatingController.class)
public class RatingControllerTest {
    @Autowired
    MockMvc mvc;

    @MockitoBean
    StoreService service;

    @Test
    void postCreatesRating() throws Exception {
        when(service.addRating(new RatingRequest(1L, 5, "super"))).thenReturn(
                new RatingResponse(10L, 1L, 5, "super", LocalDateTime.of(2026, 11, 30, 12, 0)));
        mvc.perform(post("/api/rating").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":1,\"score\":5,\"comment\":\"super\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(5))
                .andExpect(jsonPath("$.createdAt").value("2026-11-30T12:00:00"));
    }

    @Test
    void scoreOutOfRangeReturns400() throws Exception {
        when(service.addRating(new RatingRequest(1L, 7, null))).thenThrow(new InvalidDataException("skala 0–5"));
        mvc.perform(post("/api/rating").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":1,\"score\":7}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("skala 0–5"));
    }

    @Test
    void missingBranchReturns404() throws Exception {
        when(service.addRating(new RatingRequest(99L, 3, null))).thenThrow(new BranchNotFoundException("brak"));
        mvc.perform(post("/api/rating").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branchId\":99,\"score\":3}"))
                .andExpect(status().isNotFound());
    }
}
