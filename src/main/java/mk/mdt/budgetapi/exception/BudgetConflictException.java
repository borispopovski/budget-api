package mk.mdt.budgetapi.exception;

public class BudgetConflictException extends RuntimeException {
    public BudgetConflictException(String message) {
        super(message);
    }
}
