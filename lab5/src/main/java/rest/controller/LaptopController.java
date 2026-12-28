package rest.controller;

import exceptions.StoreException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rest.dto.LaptopPatchRequest;
import rest.dto.LaptopRequest;
import rest.dto.LaptopResponse;
import rest.service.StoreService;

import java.net.URI;

@RestController
@RequestMapping("/api/laptop")
public class LaptopController {
    private final StoreService service;

    public LaptopController(StoreService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<LaptopResponse> addLaptop(@RequestBody LaptopRequest request) throws StoreException {
        LaptopResponse created = service.addLaptop(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLaptop(@PathVariable long id) throws StoreException {
        service.removeLaptop(id);
    }

    @GetMapping("/{id}")
    public LaptopResponse getLaptop(@PathVariable long id) throws StoreException {
        return service.getLaptop(id);
    }

    @PatchMapping("/{id}")
    public LaptopResponse updateLaptop(@PathVariable long id, @RequestBody LaptopPatchRequest request)
            throws StoreException {
        return service.updateLaptop(id, request);
    }

    @PostMapping("/{id}/reserve")
    public LaptopResponse reserve(@PathVariable long id) throws StoreException {
        return service.reserveLaptop(id);
    }
}
