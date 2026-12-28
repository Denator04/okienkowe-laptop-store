package rest.controller;

import exceptions.StoreException;
import model.ConditionStat;
import model.LaptopCondition;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import rest.dto.BranchRequest;
import rest.dto.BranchResponse;
import rest.dto.FillResponse;
import rest.dto.LaptopResponse;
import rest.dto.RatingResponse;
import rest.service.StoreService;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/branch")
public class BranchController {
    static final MediaType TEXT_CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final StoreService service;

    public BranchController(StoreService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<BranchResponse> addBranch(@RequestBody BranchRequest request) throws StoreException {
        BranchResponse created = service.addBranch(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBranch(@PathVariable long id) throws StoreException {
        service.removeBranch(id);
    }

    @GetMapping("/{id}")
    public BranchResponse getBranch(@PathVariable long id) throws StoreException {
        return service.getBranch(id);
    }

    @GetMapping("/{id}/laptop")
    public List<LaptopResponse> getLaptops(@PathVariable long id,
                                           @RequestParam(required = false) String q,
                                           @RequestParam(required = false) LaptopCondition condition,
                                           @RequestParam(defaultValue = "id") String sort) throws StoreException {
        return service.getLaptops(id, q, condition, "price".equals(sort));
    }

    @GetMapping("/{id}/laptop/max")
    public LaptopResponse mostExpensive(@PathVariable long id) throws StoreException {
        return service.mostExpensive(id);
    }

    @GetMapping("/{id}/fill")
    public FillResponse fill(@PathVariable long id) throws StoreException {
        return service.fill(id);
    }

    @GetMapping("/{id}/stats")
    public List<ConditionStat> stats(@PathVariable long id) throws StoreException {
        return service.conditionStats(id);
    }

    @GetMapping("/{id}/rating")
    public List<RatingResponse> ratings(@PathVariable long id) throws StoreException {
        return service.getRatings(id);
    }

    @GetMapping("/{id}/csv")
    public ResponseEntity<String> branchCsv(@PathVariable long id) throws StoreException {
        return csv(service.branchCsv(id), "oddzial-" + id + ".csv");
    }

    @GetMapping("/csv")
    public ResponseEntity<String> allBranchesCsv() throws StoreException {
        return csv(service.allBranchesCsv(), "oddzialy.csv");
    }

    private static ResponseEntity<String> csv(String body, String fileName) {
        return ResponseEntity.ok()
                .contentType(TEXT_CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(fileName).build().toString())
                .body(body);
    }
}
