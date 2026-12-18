package lhm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The client of the hospital. Inherits from Person. */
public class Patient extends Person {
    private final String address;
    private final LocalDate dateOfBirth;
    private final MedicalHistory medicalHistory;                          // multiplicity 1
    private final List<Appointment> appointments = new ArrayList<>();      // multiplicity 0..*
    private final List<TreatmentCourse> treatmentCourses = new ArrayList<>();

    public Patient(int id, String name, String email, String phone, String address,
                   LocalDate dateOfBirth, MedicalHistory medicalHistory) {
        super(id, name, email, phone);
        OclRules.invPatient(dateOfBirth, medicalHistory); // INV2
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.medicalHistory = medicalHistory;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public MedicalHistory getMedicalHistory() {
        return medicalHistory;
    }

    public List<Appointment> getAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public List<TreatmentCourse> getTreatmentCourses() {
        return Collections.unmodifiableList(treatmentCourses);
    }

    /** Messages 1 and 2 of the sequence diagram: the patient asks the system for an appointment. */
    public Appointment requestAppointment(LHMSystem system, String channel) {
        return system.requestAppointment(getPersonId(), channel);
    }

    /** Message 13: the patient accepts the estimate. */
    public boolean agreeToEstimate(LHMSystem system, int estimateId) {
        return system.agreeToEstimate(estimateId);
    }

    void addAppointment(Appointment a) {
        appointments.add(a);
    }

    void addTreatmentCourse(TreatmentCourse c) {
        treatmentCourses.add(c);
    }
}