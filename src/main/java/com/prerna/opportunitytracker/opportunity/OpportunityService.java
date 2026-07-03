package com.prerna.opportunitytracker.opportunity;

import com.prerna.opportunitytracker.exception.ResourceNotFoundException;
import com.prerna.opportunitytracker.opportunity.dto.OpportunityRequest;
import com.prerna.opportunitytracker.opportunity.dto.OpportunityResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OpportunityService {

    private final OpportunityRepository repository;

    @Transactional(readOnly = true)
    public List<OpportunityResponse> findAll() {
        return repository.findAll().stream()
                .map(OpportunityResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OpportunityResponse findById(Long id) {
        return repository.findById(id)
                .map(OpportunityResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Opportunity not found: id=" + id));
    }

    public OpportunityResponse create(OpportunityRequest request) {
        String owner = SecurityContextHolder.getContext().getAuthentication().getName();
        Opportunity saved = repository.save(Opportunity.builder()
                .name(request.name())
                .accountName(request.accountName())
                .stage(request.stage())
                .amount(request.amount())
                .ownerUsername(owner)
                .build());
        return OpportunityResponse.from(saved);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Opportunity not found: id=" + id);
        }
        repository.deleteById(id);
    }
}
