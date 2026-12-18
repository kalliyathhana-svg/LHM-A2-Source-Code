package lhm;

import java.time.LocalDate;

/** Bridge pattern: the refined abstraction. An appointment made for a specific reason. */
public class TreatmentAppointment extends Appointment {
    private final String reasonForVisit;
    private boolean treatmentCourseRequested;

    public TreatmentAppointment(int appointmentId, Patient patient, RequestChannel channel,
                                LocalDate requestDate, String reasonForVisit) {
        super(appointmentId, patient, channel, requestDate);
        this.reasonForVisit = reasonForVisit;
    }

    @Override
    public void submitRequest(int patientId) {
        if (reasonForVisit == null || reasonForVisit.isBlank()) {
            throw new IllegalStateException("A treatment appointment needs a reason for the visit");
        }
        super.submitRequest(patientId);
    }

    public String getReasonForVisit() {
        return reasonForVisit;
    }

    public void requestTreatmentCourse() {
        treatmentCourseRequested = true;
    }

    public boolean isTreatmentCourseRequested() {
        return treatmentCourseRequested;
    }
}