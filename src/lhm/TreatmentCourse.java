package lhm;

import java.time.LocalDate;

/** The treatment course that starts once the patient has agreed to the estimate. */
public class TreatmentCourse {
    public static final String CREATED = "CREATED";
    public static final String ACTIVE = "ACTIVE";

    private final int courseId;
    private final Appointment appointment;
    private final CostEstimate costEstimate;
    private final Patient patient;
    private String status = CREATED;
    private LocalDate startDate;

    public TreatmentCourse(int courseId, Appointment appointment, CostEstimate costEstimate, Patient patient) {
        OclRules.invTreatmentCourse(costEstimate, appointment); // INV6
        this.courseId = courseId;
        this.appointment = appointment;
        this.costEstimate = costEstimate;
        this.patient = patient;
    }

    public void start() {
        this.status = ACTIVE;
        this.startDate = LocalDate.now();
    }

    public int getCourseId() {
        return courseId;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public CostEstimate getCostEstimate() {
        return costEstimate;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }
}