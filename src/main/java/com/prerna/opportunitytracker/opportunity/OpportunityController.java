package com.prerna.opportunitytracker.opportunity;

import com.prerna.opportunitytracker.opportunity.dto.OpportunityRequest;
import com.prerna.opportunitytracker.opportunity.dto.OpportunityResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/opportunities")
@RequiredArgsConstructor
public class OpportunityController {

    private final OpportunityService service;

    /** Any authenticated user can read. */
    @GetMapping
    public List<OpportunityResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public OpportunityResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Only SALES_MANAGER may create. */
    @PostMapping
    @PreAuthorize("hasRole('SALES_MANAGER')")
    public ResponseEntity<OpportunityResponse> create(@Valid @RequestBody OpportunityRequest request) {
        OpportunityResponse created = service.create(request);
        return ResponseEntity
                .created(URI.create("/opportunities/" + created.id()))
                .body(created);
    }

    /** Only SALES_MANAGER may delete. */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SALES_MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
