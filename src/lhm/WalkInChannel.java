package lhm;

/** Bridge pattern: concrete implementor for patients who come to the hospital. */
public class WalkInChannel implements RequestChannel {
    private final String receptionDesk;

    public WalkInChannel(String receptionDesk) {
        this.receptionDesk = receptionDesk;
    }

    @Override
    public boolean receiveRequest(int patientId) {
        return patientId > 0 && receptionDesk != null && !receptionDesk.isBlank();
    }

    @Override
    public void confirm(int appointmentId) {
        System.out.println("  (walk-in) Confirmation for appointment " + appointmentId + " given at " + receptionDesk);
    }

    @Override
    public String toString() {
        return "WALKIN (" + receptionDesk + ")";
    }
}