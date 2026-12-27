package mk.mdt.budgetapi.exception;

public class BudgetNotFoundException extends RuntimeException {
    public BudgetNotFoundException(Long id) {
        super("An annual budget with id %d does not exist.".formatted(id));
    }
}
