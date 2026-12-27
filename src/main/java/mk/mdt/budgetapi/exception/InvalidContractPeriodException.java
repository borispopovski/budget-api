package mk.mdt.budgetapi.exception;

public class InvalidContractPeriodException extends RuntimeException {
    public InvalidContractPeriodException() {
        super("The contract end date must be on or after its start date.");
    }
}
