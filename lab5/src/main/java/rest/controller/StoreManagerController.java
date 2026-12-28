package rest.controller;

import exceptions.StoreException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rest.dto.BranchResponse;
import rest.service.StoreService;

import java.util.List;

@RestController
@RequestMapping("/api/storemanager")
public class StoreManagerController {
    private final StoreService service;

    public StoreManagerController(StoreService service) {
        this.service = service;
    }

    @GetMapping
    public List<BranchResponse> getBranches() throws StoreException {
        return service.getBranches();
    }
}
