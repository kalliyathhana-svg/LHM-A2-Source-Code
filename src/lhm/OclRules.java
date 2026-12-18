package lhm;

import java.time.LocalDate;
import java.util.Set;

/**
 * Task 2: the business rules written in OCL (in the comments) and implemented in Java.
 * Each rule has an id (INV = invariant, PRE = pre-condition, POST = post-condition).
 * OCL operations map to Java streams: exists = anyMatch, forAll = allMatch, size() = size().
 */
public final class OclRules {
    public static final Set<String> CHANNELS = Set.of("ONLINE", "WALKIN");

    private OclRules() {
    }

    private static void check(boolean condition, String ruleId, String message) {
        if (!condition) {
            throw new ConstraintViolationException(ruleId, message);
        }
    }

    // ------------------------------------------------------------------ invariants

    /*
     * INV1  context Person
     *       inv: self.name.size() > 0 and self.email.matches('.+@.+\\..+')
     */
    public static void invPerson(String name, String email) {
        check(name != null && !name.isBlank(), "INV1", "A person must have a name");
        check(email != null && email.matches(".+@.+\\..+"), "INV1", "A person must have a valid email address");
    }

    /*
     * INV2  context Patient
     *       inv: self.medicalHistory->size() = 1 and self.dateOfBirth < Date::today()
     */
    public static void invPatient(LocalDate dateOfBirth, MedicalHistory history) {
        check(history != null, "INV2", "A patient must have exactly one medical history");
        check(dateOfBirth != null && dateOfBirth.isBefore(LocalDate.now()), "INV2", "The date of birth must be in the past");
    }

    /*
     * INV3  context Appointment
     *       inv: (self.status <> 'PENDING' and self.status <> 'CLOSED') implies self.practitioner->size() >= 1
     * INV4  context Appointment
     *       inv: self.costEstimate->notEmpty() implies self.practitioner->notEmpty()
     *       inv: self.treatmentCourse->notEmpty() implies self.costEstimate.agreed = true
     */
    public static void invAppointment(Appointment a) {
        boolean open = !AppointmentStatus.PENDING.equals(a.getStatus()) && !AppointmentStatus.CLOSED.equals(a.getStatus());
        check(!open || a.getPractitioners().size() >= 1, "INV3", "An allocated appointment needs at least one practitioner");
        check(a.getCostEstimate() == null || !a.getPractitioners().isEmpty(), "INV4", "An estimate needs a practitioner");
        check(a.getTreatmentCourse() == null || (a.getCostEstimate() != null && a.getCostEstimate().isAgreed()),
                "INV4", "A treatment course needs an agreed estimate");
    }

    /*
     * INV5  context CostEstimate
     *       inv: self.amount > 0
     */
    public static void invCostEstimate(double amount) {
        check(amount > 0, "INV5", "The estimate amount must be greater than zero");
    }

    /*
     * INV6  context TreatmentCourse
     *       inv: self.costEstimate.agreed = true and self.costEstimate.appointment = self.appointment
     */
    public static void invTreatmentCourse(CostEstimate estimate, Appointment appointment) {
        check(estimate != null && estimate.isAgreed(), "INV6", "A course needs an agreed estimate");
        check(estimate.getAppointment() == appointment, "INV6", "The estimate must belong to the same appointment");
    }

    // ------------------------------------------------------------------ requestAppointment

    /*
     * PRE1  context LHMSystem::requestAppointment(patientId : Integer, channel : String) : Appointment
     *       pre: self.patient->exists(p | p.personId = patientId)
     *            and Set{'ONLINE', 'WALKIN'}->includes(channel)
     */
    public static void preRequestAppointment(boolean patientExists, String channel) {
        check(patientExists, "PRE1", "The patient must be registered");
        check(channel != null && CHANNELS.contains(channel), "PRE1", "The channel must be ONLINE or WALKIN");
    }

    /*
     * POST1 post: result.status = 'PENDING' and self.appointment->includes(result)
     *             and result.patient.personId = patientId
     */
    public static void postRequestAppointment(Appointment result, boolean stored, int patientId) {
        check(AppointmentStatus.PENDING.equals(result.getStatus()) && stored
                && result.getPatient().getPersonId() == patientId, "POST1", "The new appointment must be PENDING and stored");
    }

    // ------------------------------------------------------------------ allocatePractitioner

    /*
     * PRE2  context LHMSystem::allocatePractitioner(appointmentId : Integer)
     *       pre: appointment.status = 'PENDING' and self.practitioner->exists(p | p.available)
     */
    public static void preAllocatePractitioner(Appointment a, boolean someoneAvailable) {
        check(AppointmentStatus.PENDING.equals(a.getStatus()), "PRE2", "The appointment must be PENDING");
        check(someoneAvailable, "PRE2", "No practitioner is available");
    }

    /*
     * POST2 post: appointment.status = 'ALLOCATED' and appointment.practitioner->size() >= 1
     *             and appointment.practitioner->forAll(p | p.available)
     */
    public static void postAllocatePractitioner(Appointment a) {
        check(AppointmentStatus.ALLOCATED.equals(a.getStatus()) && a.getPractitioners().size() >= 1
                && a.getPractitioners().stream().allMatch(Practitioner::isAvailable),
                "POST2", "The appointment must be ALLOCATED to available practitioners");
    }

    // ------------------------------------------------------------------ allocateAdditionalPractitioners

    /*
     * PRE3  context LHMSystem::allocateAdditionalPractitioners(appointmentId : Integer)
     *       pre: appointment.complex = true and appointment.status = 'ALLOCATED'
     */
    public static void preAllocateAdditional(Appointment a) {
        check(a.isComplex() && AppointmentStatus.ALLOCATED.equals(a.getStatus()), "PRE3",
                "Extra practitioners are only for complex, allocated appointments");
    }

    /*
     * POST3 post: appointment.practitioner->size() >= appointment.practitioner@pre->size()
     */
    public static void postAllocateAdditional(Appointment a, int sizeBefore) {
        check(a.getPractitioners().size() >= sizeBefore, "POST3", "No practitioner may be lost");
    }

    // ------------------------------------------------------------------ recordCostEstimate

    /*
     * PRE4  context LHMSystem::recordCostEstimate(appointmentId : Integer, amount : Real) : CostEstimate
     *       pre: amount > 0 and appointment.status = 'ALLOCATED' and appointment.costEstimate->isEmpty()
     */
    public static void preRecordCostEstimate(Appointment a, double amount) {
        check(amount > 0, "PRE4", "The amount must be greater than zero");
        check(AppointmentStatus.ALLOCATED.equals(a.getStatus()), "PRE4", "A practitioner must be allocated first");
        check(a.getCostEstimate() == null, "PRE4", "The appointment already has an estimate");
    }

    /*
     * POST4 post: appointment.costEstimate->notEmpty()
     *             and appointment.practitioner->includes(appointment.costEstimate.preparedBy)
     *             and appointment.status = 'ESTIMATED' and appointment.costEstimate.amount = amount
     */
    public static void postRecordCostEstimate(Appointment a, double amount) {
        CostEstimate e = a.getCostEstimate();
        check(e != null && a.getPractitioners().contains(e.getPreparedBy())
                && AppointmentStatus.ESTIMATED.equals(a.getStatus()) && e.getAmount() == amount,
                "POST4", "The estimate must be linked and prepared by an allocated practitioner");
    }

    // ------------------------------------------------------------------ agreeToEstimate

    /*
     * PRE5  context LHMSystem::agreeToEstimate(estimateId : Integer) : Boolean
     *       pre: estimate->notEmpty() and estimate.agreed = false
     *            and estimate.appointment.status = 'ESTIMATED'
     */
    public static void preAgreeToEstimate(CostEstimate e) {
        check(e != null, "PRE5", "The estimate does not exist");
        check(!e.isAgreed() && AppointmentStatus.ESTIMATED.equals(e.getAppointment().getStatus()),
                "PRE5", "The estimate is not waiting for an answer");
    }

    /*
     * POST5 post: estimate.agreed = true and estimate.appointment.status = 'AGREED'
     */
    public static void postAgreeToEstimate(CostEstimate e) {
        check(e.isAgreed() && AppointmentStatus.AGREED.equals(e.getAppointment().getStatus()),
                "POST5", "The estimate must be agreed and the appointment AGREED");
    }

    // ------------------------------------------------------------------ createTreatmentCourse

    /*
     * PRE6  context LHMSystem::createTreatmentCourse(appointmentId : Integer) : TreatmentCourse
     *       pre: appointment.status = 'AGREED' and appointment.costEstimate->notEmpty()
     *            and appointment.costEstimate.agreed = true and appointment.treatmentCourse->isEmpty()
     */
    public static void preCreateTreatmentCourse(Appointment a) {
        check(a.getCostEstimate() != null && a.getCostEstimate().isAgreed()
                && AppointmentStatus.AGREED.equals(a.getStatus()),
                "PRE6", "The patient must agree to the estimate first");
        check(a.getTreatmentCourse() == null, "PRE6", "The appointment already has a treatment course");
    }

    /*
     * POST6 post: appointment.treatmentCourse->notEmpty() and result.appointment = appointment
     *             and appointment.status = 'COURSE_CREATED'
     */
    public static void postCreateTreatmentCourse(Appointment a, TreatmentCourse c) {
        check(a.getTreatmentCourse() != null && c.getAppointment() == a
                && AppointmentStatus.COURSE_CREATED.equals(a.getStatus()),
                "POST6", "The course must be linked and the appointment COURSE_CREATED");
    }

    // ------------------------------------------------------------------ declineEstimate

    /*
     * PRE7  context LHMSystem::declineEstimate(estimateId : Integer)
     *       pre: estimate->notEmpty() and estimate.agreed = false
     *            and estimate.appointment.status = 'ESTIMATED'
     */
    public static void preDeclineEstimate(CostEstimate e) {
        check(e != null, "PRE7", "The estimate does not exist");
        check(!e.isAgreed() && AppointmentStatus.ESTIMATED.equals(e.getAppointment().getStatus()),
                "PRE7", "Only an estimate that is waiting for an answer can be declined");
    }

    /*
     * POST7 post: estimate.appointment.status = 'CLOSED' and estimate.appointment.treatmentCourse->isEmpty()
     */
    public static void postDeclineEstimate(CostEstimate e) {
        check(AppointmentStatus.CLOSED.equals(e.getAppointment().getStatus())
                && e.getAppointment().getTreatmentCourse() == null,
                "POST7", "A declined appointment must be CLOSED with no course");
    }
}