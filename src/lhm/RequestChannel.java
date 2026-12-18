package lhm;

/** Bridge pattern: the implementor interface. Appointment only knows this interface. */
public interface RequestChannel {
    boolean receiveRequest(int patientId);

    void confirm(int appointmentId);
}