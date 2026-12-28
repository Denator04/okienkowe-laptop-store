package rest.controller;

import exceptions.StoreException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import rest.dto.RatingRequest;
import rest.dto.RatingResponse;
import rest.service.StoreService;

@RestController
@RequestMapping("/api/rating")
public class RatingController {
    private final StoreService service;

    public RatingController(StoreService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RatingResponse addRating(@RequestBody RatingRequest request) throws StoreException {
        return service.addRating(request);
    }
}
