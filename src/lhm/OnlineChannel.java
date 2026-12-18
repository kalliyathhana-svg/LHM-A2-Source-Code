package lhm;

/** Bridge pattern: concrete implementor for requests made through the web portal. */
public class OnlineChannel implements RequestChannel {
    private final String portalSessionId;

    public OnlineChannel(String portalSessionId) {
        this.portalSessionId = portalSessionId;
    }

    @Override
    public boolean receiveRequest(int patientId) {
        return patientId > 0 && portalSessionId != null && !portalSessionId.isBlank();
    }

    @Override
    public void confirm(int appointmentId) {
        System.out.println("  (online) Confirmation for appointment " + appointmentId + " sent through the portal");
    }

    @Override
    public String toString() {
        return "ONLINE (session " + portalSessionId + ")";
    }
}