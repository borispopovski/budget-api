package mk.mdt.budgetapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mk.mdt.budgetapi.dto.AnnualBudgetRequest;
import mk.mdt.budgetapi.dto.AnnualBudgetResponse;
import mk.mdt.budgetapi.entity.Role;
import mk.mdt.budgetapi.entity.User;
import mk.mdt.budgetapi.service.AnnualBudgetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class AnnualBudgetController {

    private final AnnualBudgetService annualBudgetService;

    @GetMapping
    public ResponseEntity<List<AnnualBudgetResponse>> getBudgets(
            @AuthenticationPrincipal User user
    ) {
        boolean administrator = user.getRole() == Role.ROLE_ADMINISTRATOR;
        return ResponseEntity.ok(annualBudgetService.findVisible(administrator));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    public ResponseEntity<AnnualBudgetResponse> createDraft(
            @Valid @RequestBody AnnualBudgetRequest request,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(annualBudgetService.createDraft(request, user));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('ROLE_ADMINISTRATOR')")
    public ResponseEntity<AnnualBudgetResponse> approve(
            @PathVariable Long id,
            @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(annualBudgetService.approve(id, user));
    }
}
