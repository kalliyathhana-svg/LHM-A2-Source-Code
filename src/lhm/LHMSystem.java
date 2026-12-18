package lhm;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The «system» class. It carries out the use case "Request Appointment and Start Patient
 * Treatment Course". Every operation checks its pre-condition, does the work, then checks the
 * post-condition and the invariants of the appointment (see OclRules).
 */
public class LHMSystem {
    public static final int MAX_ADDITIONAL_PRACTITIONERS = 2;

    private final Map<Integer, Patient> patients = new LinkedHashMap<>();
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final Map<Integer, Appointment> appointments = new LinkedHashMap<>();
    private final Map<Integer, CostEstimate> estimates = new LinkedHashMap<>();
    private final Map<Integer, TreatmentCourse> courses = new LinkedHashMap<>();

    private int nextAppointmentId = 1000;
    private int nextEstimateId = 5000;
    private int nextCourseId = 9000;

    // ------------------------------------------------------------ registration

    public void registerPatient(Patient p) {
        patients.put(p.getPersonId(), p);
    }

    public void registerPractitioner(Practitioner p) {
        practitioners.add(p);
    }

    public int getPatientCount() {
        return patients.size();
    }

    public List<Practitioner> getPractitioners() {
        return Collections.unmodifiableList(practitioners);
    }

    public Patient findPatient(int patientId) {
        Patient p = patients.get(patientId);
        if (p == null) {
            throw new IllegalArgumentException("Unknown patient " + patientId);
        }
        return p;
    }

    public Appointment findAppointment(int appointmentId) {
        Appointment a = appointments.get(appointmentId);
        if (a == null) {
            throw new IllegalArgumentException("Unknown appointment " + appointmentId);
        }
        return a;
    }

    // ------------------------------------------------------------ messages 1 to 4

    public Appointment requestAppointment(int patientId, String channel) {
        String ch = channel == null ? null : channel.trim().toUpperCase();
        OclRules.preRequestAppointment(patients.containsKey(patientId), ch);
        Patient patient = patients.get(patientId);
        RequestChannel channelObject = newChannel(ch);
        Appointment a = new Appointment(nextAppointmentId++, patient, channelObject, LocalDate.now());
        register(a, patient);
        return a;
    }

    /** A request made for a specific reason (uses the refined abstraction of the Bridge). */
    public Appointment requestTreatmentAppointment(int patientId, String channel, String reason) {
        String ch = channel == null ? null : channel.trim().toUpperCase();
        OclRules.preRequestAppointment(patients.containsKey(patientId), ch);
        Patient patient = patients.get(patientId);
        RequestChannel channelObject = newChannel(ch);
        Appointment a = new TreatmentAppointment(nextAppointmentId++, patient, channelObject, LocalDate.now(), reason);
        register(a, patient);
        return a;
    }

    private RequestChannel newChannel(String ch) {
        return "ONLINE".equals(ch) ? new OnlineChannel("SESSION-" + nextAppointmentId) : new WalkInChannel("Reception desk 1");
    }

    private void register(Appointment a, Patient patient) {
        a.submitRequest(patient.getPersonId());
        appointments.put(a.getAppointmentId(), a);
        patient.addAppointment(a);
        OclRules.postRequestAppointment(a, appointments.containsKey(a.getAppointmentId()), patient.getPersonId());
        OclRules.invAppointment(a);
    }

    // ------------------------------------------------------------ messages 5 to 8

    public MedicalHistory retrieveMedicalHistory(int patientId) {
        return findPatient(patientId).getMedicalHistory();
    }

    public Practitioner allocatePractitioner(int appointmentId) {
        Appointment a = findAppointment(appointmentId);
        Practitioner first = practitioners.stream().filter(Practitioner::isAvailable).findFirst().orElse(null);
        OclRules.preAllocatePractitioner(a, first != null);
        a.addPractitioner(first);
        a.setStatus(AppointmentStatus.ALLOCATED);
        OclRules.postAllocatePractitioner(a);
        OclRules.invAppointment(a);
        return first;
    }

    public List<Practitioner> allocateAdditionalPractitioners(int appointmentId) {
        Appointment a = findAppointment(appointmentId);
        OclRules.preAllocateAdditional(a);
        int before = a.getPractitioners().size();
        List<Practitioner> added = new ArrayList<>();
        for (Practitioner p : practitioners) {
            if (added.size() == MAX_ADDITIONAL_PRACTITIONERS) {
                break;
            }
            if (p.isAvailable() && !a.getPractitioners().contains(p)) {
                a.addPractitioner(p);
                added.add(p);
            }
        }
        OclRules.postAllocateAdditional(a, before);
        OclRules.invAppointment(a);
        return added;
    }

    // ------------------------------------------------------------ messages 9 to 12

    public CostEstimate recordCostEstimate(int appointmentId, double amount) {
        Appointment a = findAppointment(appointmentId);
        OclRules.preRecordCostEstimate(a, amount);
        CostEstimate e = new CostEstimate(nextEstimateId++, a, a.getPractitioners().get(0), amount);
        estimates.put(e.getEstimateId(), e);
        a.setCostEstimate(e);
        a.setStatus(AppointmentStatus.ESTIMATED);
        OclRules.postRecordCostEstimate(a, amount);
        OclRules.invAppointment(a);
        return e;
    }

    // ------------------------------------------------------------ messages 13 to 18

    public boolean agreeToEstimate(int estimateId) {
        CostEstimate e = estimates.get(estimateId);
        OclRules.preAgreeToEstimate(e);
        e.markAgreed();
        e.getAppointment().setStatus(AppointmentStatus.AGREED);
        OclRules.postAgreeToEstimate(e);
        OclRules.invAppointment(e.getAppointment());
        return true;
    }

    /** The alternative branch of the sequence diagram: the patient says no. */
    public void declineEstimate(int estimateId) {
        CostEstimate e = estimates.get(estimateId);
        OclRules.preDeclineEstimate(e);
        e.getAppointment().setStatus(AppointmentStatus.CLOSED);
        OclRules.postDeclineEstimate(e);
        OclRules.invAppointment(e.getAppointment());
    }

    public TreatmentCourse createTreatmentCourse(int appointmentId) {
        Appointment a = findAppointment(appointmentId);
        OclRules.preCreateTreatmentCourse(a);
        TreatmentCourse c = new TreatmentCourse(nextCourseId++, a, a.getCostEstimate(), a.getPatient());
        c.start();
        courses.put(c.getCourseId(), c);
        a.setTreatmentCourse(c);
        a.setStatus(AppointmentStatus.COURSE_CREATED);
        a.getPatient().addTreatmentCourse(c);
        OclRules.postCreateTreatmentCourse(a, c);
        OclRules.invAppointment(a);
        a.confirm();
        return c;
    }

    /** The site manager can ask for the full list of treatment courses. */
    public List<TreatmentCourse> listTreatmentCourses() {
        return List.copyOf(courses.values());
    }
}