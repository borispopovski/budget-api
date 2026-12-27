package mk.mdt.budgetapi.service.impl;

import mk.mdt.budgetapi.dto.AnnualBudgetRequest;
import mk.mdt.budgetapi.entity.AnnualBudget;
import mk.mdt.budgetapi.entity.AnnualBudgetStatus;
import mk.mdt.budgetapi.entity.Role;
import mk.mdt.budgetapi.entity.User;
import mk.mdt.budgetapi.exception.BudgetConflictException;
import mk.mdt.budgetapi.repository.AnnualBudgetRepository;
import mk.mdt.budgetapi.repository.UserRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AnnualBudgetServiceImplTest {

    @Test
    void createsDraftAndStoresCreatorAndSource() {
        AnnualBudgetRepository budgetRepository = mock(AnnualBudgetRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        AnnualBudgetServiceImpl service =
                new AnnualBudgetServiceImpl(budgetRepository, userRepository);
        User creator = user(1L, "creator@example.test");
        AnnualBudgetRequest request = new AnnualBudgetRequest(
                2027, new BigDecimal("1250000.00"), "Decision 27/2027", "Initial allocation"
        );

        when(budgetRepository.existsByFiscalYear(2027)).thenReturn(false);
        when(userRepository.getReferenceById(1L)).thenReturn(creator);
        when(budgetRepository.save(any(AnnualBudget.class))).thenAnswer(invocation -> {
            AnnualBudget budget = invocation.getArgument(0);
            budget.setId(3L);
            return budget;
        });

        var response = service.createDraft(request, creator);

        assertEquals(AnnualBudgetStatus.DRAFT, response.status());
        assertEquals(2027, response.fiscalYear());
        assertEquals(new BigDecimal("1250000.00"), response.amount());
        assertEquals("Decision 27/2027", response.sourceReference());
        assertEquals(creator.getEmail(), response.createdByEmail());
        verify(budgetRepository).save(any(AnnualBudget.class));
    }

    @Test
    void doesNotAllowDuplicateFiscalYear() {
        AnnualBudgetRepository budgetRepository = mock(AnnualBudgetRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        AnnualBudgetServiceImpl service =
                new AnnualBudgetServiceImpl(budgetRepository, userRepository);
        User creator = user(1L, "creator@example.test");

        when(budgetRepository.existsByFiscalYear(2027)).thenReturn(true);

        assertThrows(
                BudgetConflictException.class,
                () -> service.createDraft(
                        new AnnualBudgetRequest(
                                2027, BigDecimal.TEN, "Decision 27/2027", null
                        ),
                        creator
                )
        );
        verify(budgetRepository, never()).save(any(AnnualBudget.class));
    }

    @Test
    void regularUsersOnlySeeApprovedBudgets() {
        AnnualBudgetRepository budgetRepository = mock(AnnualBudgetRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        AnnualBudgetServiceImpl service =
                new AnnualBudgetServiceImpl(budgetRepository, userRepository);
        AnnualBudget approved = new AnnualBudget();
        approved.setId(3L);
        approved.setFiscalYear(2027);
        approved.setAmount(BigDecimal.TEN);
        approved.setSourceReference("Decision 27/2027");
        approved.setStatus(AnnualBudgetStatus.APPROVED);
        approved.setCreatedBy(user(1L, "creator@example.test"));

        when(budgetRepository.findAllByStatusOrderByFiscalYearDescCreatedAtDesc(
                AnnualBudgetStatus.APPROVED
        )).thenReturn(List.of(approved));

        var response = service.findVisible(false);

        assertEquals(1, response.size());
        assertEquals(AnnualBudgetStatus.APPROVED, response.getFirst().status());
        verify(budgetRepository, never()).findAllByOrderByFiscalYearDescCreatedAtDesc();
    }

    @Test
    void requiresDifferentAdministratorToApproveDraft() {
        AnnualBudgetRepository budgetRepository = mock(AnnualBudgetRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        AnnualBudgetServiceImpl service =
                new AnnualBudgetServiceImpl(budgetRepository, userRepository);
        User creator = user(1L, "creator@example.test");
        AnnualBudget budget = new AnnualBudget();
        budget.setId(3L);
        budget.setFiscalYear(2027);
        budget.setAmount(BigDecimal.TEN);
        budget.setSourceReference("Decision 27/2027");
        budget.setStatus(AnnualBudgetStatus.DRAFT);
        budget.setCreatedBy(creator);

        when(budgetRepository.findWithUsersById(3L)).thenReturn(Optional.of(budget));

        assertThrows(BudgetConflictException.class, () -> service.approve(3L, creator));
        verify(budgetRepository, never()).save(any(AnnualBudget.class));
    }

    @Test
    void approvalRecordsApproverAndChangesStatus() {
        AnnualBudgetRepository budgetRepository = mock(AnnualBudgetRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        AnnualBudgetServiceImpl service =
                new AnnualBudgetServiceImpl(budgetRepository, userRepository);
        User creator = user(1L, "creator@example.test");
        User approver = user(2L, "approver@example.test");
        AnnualBudget budget = new AnnualBudget();
        budget.setId(3L);
        budget.setFiscalYear(2027);
        budget.setAmount(BigDecimal.TEN);
        budget.setSourceReference("Decision 27/2027");
        budget.setStatus(AnnualBudgetStatus.DRAFT);
        budget.setCreatedBy(creator);

        when(budgetRepository.findWithUsersById(3L)).thenReturn(Optional.of(budget));
        when(userRepository.getReferenceById(2L)).thenReturn(approver);
        when(budgetRepository.save(budget)).thenReturn(budget);

        var response = service.approve(3L, approver);

        assertEquals(AnnualBudgetStatus.APPROVED, response.status());
        assertEquals(approver.getEmail(), response.approvedByEmail());
        assertEquals(approver, budget.getApprovedBy());
        verify(budgetRepository).save(budget);
    }

    private User user(Long id, String email) {
        User user = new User("Test", "Admin", email, "unused");
        user.setId(id);
        user.setRole(Role.ROLE_ADMINISTRATOR);
        return user;
    }
}
