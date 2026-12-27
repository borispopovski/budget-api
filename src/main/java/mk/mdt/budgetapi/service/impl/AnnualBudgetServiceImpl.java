package mk.mdt.budgetapi.service.impl;

import lombok.RequiredArgsConstructor;
import mk.mdt.budgetapi.dto.AnnualBudgetRequest;
import mk.mdt.budgetapi.dto.AnnualBudgetResponse;
import mk.mdt.budgetapi.entity.AnnualBudget;
import mk.mdt.budgetapi.entity.AnnualBudgetStatus;
import mk.mdt.budgetapi.entity.User;
import mk.mdt.budgetapi.exception.BudgetConflictException;
import mk.mdt.budgetapi.exception.BudgetNotFoundException;
import mk.mdt.budgetapi.repository.AnnualBudgetRepository;
import mk.mdt.budgetapi.repository.UserRepository;
import mk.mdt.budgetapi.service.AnnualBudgetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnualBudgetServiceImpl implements AnnualBudgetService {

    private final AnnualBudgetRepository annualBudgetRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AnnualBudgetResponse> findVisible(boolean administrator) {
        List<AnnualBudget> budgets = administrator
                ? annualBudgetRepository.findAllByOrderByFiscalYearDescCreatedAtDesc()
                : annualBudgetRepository.findAllByStatusOrderByFiscalYearDescCreatedAtDesc(
                        AnnualBudgetStatus.APPROVED
                );
        return budgets.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public AnnualBudgetResponse createDraft(AnnualBudgetRequest request, User creator) {
        if (annualBudgetRepository.existsByFiscalYear(request.fiscalYear())) {
            throw new BudgetConflictException(
                    "A budget for fiscal year %d already exists.".formatted(request.fiscalYear())
            );
        }

        AnnualBudget budget = new AnnualBudget();
        budget.setFiscalYear(request.fiscalYear());
        budget.setAmount(request.amount());
        budget.setSourceReference(request.sourceReference().trim());
        budget.setNotes(request.notes() == null ? null : request.notes().trim());
        budget.setCreatedBy(userRepository.getReferenceById(creator.getId()));
        budget.setStatus(AnnualBudgetStatus.DRAFT);

        return toResponse(annualBudgetRepository.save(budget));
    }

    @Override
    @Transactional
    public AnnualBudgetResponse approve(Long id, User approver) {
        AnnualBudget budget = annualBudgetRepository.findWithUsersById(id)
                .orElseThrow(() -> new BudgetNotFoundException(id));

        if (budget.getStatus() != AnnualBudgetStatus.DRAFT) {
            throw new BudgetConflictException("Only a draft budget can be approved.");
        }
        if (budget.getCreatedBy().getId().equals(approver.getId())) {
            throw new BudgetConflictException(
                    "A different administrator must approve this budget."
            );
        }

        budget.setStatus(AnnualBudgetStatus.APPROVED);
        budget.setApprovedBy(userRepository.getReferenceById(approver.getId()));
        budget.setApprovedAt(LocalDateTime.now());
        return toResponse(annualBudgetRepository.save(budget));
    }

    private AnnualBudgetResponse toResponse(AnnualBudget budget) {
        return new AnnualBudgetResponse(
                budget.getId(),
                budget.getFiscalYear(),
                budget.getAmount(),
                budget.getSourceReference(),
                budget.getNotes(),
                budget.getStatus(),
                budget.getCreatedBy().getEmail(),
                budget.getCreatedAt(),
                budget.getApprovedBy() == null ? null : budget.getApprovedBy().getEmail(),
                budget.getApprovedAt()
        );
    }
}
