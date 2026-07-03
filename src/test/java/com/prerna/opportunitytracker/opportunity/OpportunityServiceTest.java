package com.prerna.opportunitytracker.opportunity;

import com.prerna.opportunitytracker.exception.ResourceNotFoundException;
import com.prerna.opportunitytracker.opportunity.dto.OpportunityRequest;
import com.prerna.opportunitytracker.opportunity.dto.OpportunityResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpportunityServiceTest {

    @Mock private OpportunityRepository repository;
    @InjectMocks private OpportunityService service;

    @BeforeEach
    void authenticate() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("manager", "n/a", List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void create_persists_and_maps() {
        OpportunityRequest req = new OpportunityRequest(
                "Acme - Renewal", "Acme", OpportunityStage.QUALIFICATION,
                new BigDecimal("42000"));

        when(repository.save(any(Opportunity.class))).thenAnswer(inv -> {
            Opportunity o = inv.getArgument(0);
            o.setId(99L);
            return o;
        });

        OpportunityResponse out = service.create(req);

        assertThat(out.id()).isEqualTo(99L);
        assertThat(out.name()).isEqualTo("Acme - Renewal");
        assertThat(out.ownerUsername()).isEqualTo("manager");
        verify(repository).save(any(Opportunity.class));
    }

    @Test
    void findById_returns_mapped_response() {
        Opportunity o = Opportunity.builder()
                .id(1L).name("A").accountName("B")
                .stage(OpportunityStage.PROPOSAL).amount(new BigDecimal("10"))
                .ownerUsername("manager").build();
        when(repository.findById(1L)).thenReturn(Optional.of(o));

        OpportunityResponse out = service.findById(1L);

        assertThat(out.name()).isEqualTo("A");
        assertThat(out.stage()).isEqualTo(OpportunityStage.PROPOSAL);
    }

    @Test
    void findById_throws_when_missing() {
        when(repository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_throws_when_missing() {
        when(repository.existsById(404L)).thenReturn(false);
        assertThatThrownBy(() -> service.delete(404L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).deleteById(anyLong());
    }
}
