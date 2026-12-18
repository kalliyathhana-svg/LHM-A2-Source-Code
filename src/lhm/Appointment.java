package lhm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bridge pattern: the abstraction. It delegates the request work to a RequestChannel. */
public class Appointment {
    private final int appointmentId;
    private final LocalDate requestDate;
    private final Patient patient;
    protected final RequestChannel channel;
    private String status = AppointmentStatus.PENDING;
    private boolean complex;
    private final List<Practitioner> practitioners = new ArrayList<>();   // 1..* once allocated
    private CostEstimate costEstimate;                                      // 0..1
    private TreatmentCourse treatmentCourse;                                // 0..1

    public Appointment(int appointmentId, Patient patient, RequestChannel channel, LocalDate requestDate) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.channel = channel;
        this.requestDate = requestDate;
    }

    /** Message 2 and 3: the appointment passes the request to its channel. */
    public void submitRequest(int patientId) {
        if (!channel.receiveRequest(patientId)) {
            throw new IllegalStateException("The request channel rejected the request");
        }
    }

    public void confirm() {
        channel.confirm(appointmentId);
    }

    public int getAppointmentId() {
        return appointmentId;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public Patient getPatient() {
        return patient;
    }

    public RequestChannel getChannel() {
        return channel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isComplex() {
        return complex;
    }

    public void markComplex() {
        this.complex = true;
    }

    public List<Practitioner> getPractitioners() {
        return Collections.unmodifiableList(practitioners);
    }

    public CostEstimate getCostEstimate() {
        return costEstimate;
    }

    public TreatmentCourse getTreatmentCourse() {
        return treatmentCourse;
    }

    void addPractitioner(Practitioner p) {
        practitioners.add(p);
    }

    void setCostEstimate(CostEstimate e) {
        this.costEstimate = e;
    }

    void setTreatmentCourse(TreatmentCourse c) {
        this.treatmentCourse = c;
    }
}