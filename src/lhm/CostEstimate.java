package lhm;

/** The cost estimate prepared by the contact practitioner. */
public class CostEstimate {
    private final int estimateId;
    private final Appointment appointment;
    private final Practitioner preparedBy;
    private final double amount;
    private boolean agreed;

    public CostEstimate(int estimateId, Appointment appointment, Practitioner preparedBy, double amount) {
        OclRules.invCostEstimate(amount); // INV5
        this.estimateId = estimateId;
        this.appointment = appointment;
        this.preparedBy = preparedBy;
        this.amount = amount;
    }

    public int getEstimateId() {
        return estimateId;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public Practitioner getPreparedBy() {
        return preparedBy;
    }

    public double getAmount() {
        return amount;
    }

    public boolean isAgreed() {
        return agreed;
    }

    public void markAgreed() {
        this.agreed = true;
    }
}