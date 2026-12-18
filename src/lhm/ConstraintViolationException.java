package lhm;

/** Thrown when a business rule (an OCL invariant, pre-condition or post-condition) is broken. */
public class ConstraintViolationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String ruleId;

    public ConstraintViolationException(String ruleId, String message) {
        super("[" + ruleId + "] " + message);
        this.ruleId = ruleId;
    }

    public String getRuleId() {
        return ruleId;
    }
}