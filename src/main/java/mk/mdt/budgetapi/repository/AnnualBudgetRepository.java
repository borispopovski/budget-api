package mk.mdt.budgetapi.repository;

import mk.mdt.budgetapi.entity.AnnualBudget;
import mk.mdt.budgetapi.entity.AnnualBudgetStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnnualBudgetRepository extends JpaRepository<AnnualBudget, Long> {

    boolean existsByFiscalYear(Integer fiscalYear);

    @EntityGraph(attributePaths = {"createdBy", "approvedBy"})
    List<AnnualBudget> findAllByOrderByFiscalYearDescCreatedAtDesc();

    @EntityGraph(attributePaths = {"createdBy", "approvedBy"})
    List<AnnualBudget> findAllByStatusOrderByFiscalYearDescCreatedAtDesc(
            AnnualBudgetStatus status
    );

    @EntityGraph(attributePaths = {"createdBy", "approvedBy"})
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AnnualBudget> findWithUsersById(Long id);
}
