package mk.mdt.budgetapi.service;

import mk.mdt.budgetapi.dto.AnnualBudgetRequest;
import mk.mdt.budgetapi.dto.AnnualBudgetResponse;
import mk.mdt.budgetapi.entity.User;

import java.util.List;

public interface AnnualBudgetService {
    List<AnnualBudgetResponse> findVisible(boolean administrator);

    AnnualBudgetResponse createDraft(AnnualBudgetRequest request, User creator);

    AnnualBudgetResponse approve(Long id, User approver);
}
