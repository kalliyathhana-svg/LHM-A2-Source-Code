package lhm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** Tests for the object orientation principles (Task 1) and the invariants INV1 to INV6 (Task 2). */
public class ObjectOrientationAndInvariantTest {

    private void expectRule(String ruleId, Runnable action) {
        try {
            action.run();
            fail("Expected rule " + ruleId + " to be violated");
        } catch (ConstraintViolationException e) {
            assertEquals(ruleId, e.getRuleId());
        }
    }

    private MedicalHistory emptyHistory() {
        return new MedicalHistory(1, List.of(), List.of());
    }

    private Patient patient() {
        return new Patient(1, "Test Patient", "test@example.com", "000", "Addr",
                LocalDate.of(1990, 1, 1), emptyHistory());
    }

    // ------------------------------------------------------------ object orientation

    @Test
    public void abstraction_personIsAbstract() {
        assertTrue(Modifier.isAbstract(Person.class.getModifiers()));
    }

    @Test
    public void inheritance_subclassesAreSpecialisedPeople() {
        assertTrue(Person.class.isAssignableFrom(Patient.class));
        assertTrue(Person.class.isAssignableFrom(Practitioner.class));
        assertTrue(Practitioner.class.isAssignableFrom(Surgeon.class));
        assertTrue(Practitioner.class.isAssignableFrom(Consultant.class));
    }

    @Test
    public void polymorphism_sameCallGivesDifferentEstimates() {
        Appointment a = new Appointment(1, patient(), new OnlineChannel("S1"), LocalDate.now());
        List<Practitioner> all = List.of(
                new Practitioner(1, "GP", "gp@example.com", "0", "General", true),
                new Surgeon(2, "Surgeon", "s@example.com", "0", true),
                new Consultant(3, "Consultant", "c@example.com", "0", true));
        List<Double> estimates = new ArrayList<>();
        for (Practitioner p : all) {
            estimates.add(p.estimateCost(a)); // same call, the overridden method runs
        }
        assertEquals(List.of(100.0, 1200.0, 300.0), estimates);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void encapsulation_allergiesCannotBeChangedFromOutside() {
        new MedicalHistory(1, List.of("Latex"), List.of()).getAllergies().add("Dust");
    }

    @Test
    public void encapsulation_historyKeepsItsOwnCopyOfTheList() {
        List<String> source = new ArrayList<>(List.of("Latex"));
        MedicalHistory h = new MedicalHistory(1, source, List.of());
        source.add("Dust");
        assertEquals(1, h.getAllergies().size());
    }

    @Test
    public void bridge_theAppointmentWorksWithAnyChannel() {
        List<RequestChannel> channels = List.of(new OnlineChannel("S1"), new WalkInChannel("Desk 2"));
        for (RequestChannel channel : channels) {
            Appointment a = new Appointment(1, patient(), channel, LocalDate.now());
            a.submitRequest(1); // no exception, whichever channel is behind it
            assertEquals(channel, a.getChannel());
        }
    }

    @Test
    public void bridge_refinedAbstractionNeedsAReason() {
        TreatmentAppointment t = new TreatmentAppointment(1, patient(), new OnlineChannel("S1"), LocalDate.now(), " ");
        try {
            t.submitRequest(1);
            fail("A treatment appointment without a reason must be rejected");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    @Test
    public void bridge_channelRejectsAnInvalidPatientId() {
        assertTrue(new OnlineChannel("S1").receiveRequest(5));
        assertFalse(new OnlineChannel("S1").receiveRequest(0));
        assertFalse(new WalkInChannel("Desk").receiveRequest(-1));
    }

    // ------------------------------------------------------------ invariants

    @Test
    public void inv1_personNeedsNameAndValidEmail() {
        expectRule("INV1", () -> new Patient(1, "", "a@b.com", "0", "A", LocalDate.of(1990, 1, 1), emptyHistory()));
        expectRule("INV1", () -> new Patient(1, "Ann", "not-an-email", "0", "A", LocalDate.of(1990, 1, 1), emptyHistory()));
        expectRule("INV1", () -> new Surgeon(2, "Dr X", null, "0", true));
    }

    @Test
    public void inv2_patientNeedsOneHistoryAndAPastBirthDate() {
        expectRule("INV2", () -> new Patient(1, "Ann", "a@b.com", "0", "A", LocalDate.of(1990, 1, 1), null));
        expectRule("INV2", () -> new Patient(1, "Ann", "a@b.com", "0", "A", LocalDate.now().plusDays(1), emptyHistory()));
    }

    @Test
    public void inv3_allocatedAppointmentNeedsAPractitioner() {
        Appointment a = new Appointment(1, patient(), new OnlineChannel("S1"), LocalDate.now());
        a.setStatus(AppointmentStatus.ALLOCATED); // no practitioner added
        expectRule("INV3", () -> OclRules.invAppointment(a));
    }

    @Test
    public void inv4_courseNeedsAnAgreedEstimate() {
        Appointment a = new Appointment(1, patient(), new OnlineChannel("S1"), LocalDate.now());
        Practitioner p = new Surgeon(2, "Dr X", "x@example.com", "0", true);
        a.addPractitioner(p);
        a.setCostEstimate(new CostEstimate(1, a, p, 100));       // estimate not agreed
        a.setTreatmentCourse(new TreatmentCourseStub(a));        // a course exists anyway
        expectRule("INV4", () -> OclRules.invAppointment(a));
    }

    @Test
    public void inv5_estimateAmountMustBePositive() {
        Appointment a = new Appointment(1, patient(), new OnlineChannel("S1"), LocalDate.now());
        Practitioner p = new Surgeon(2, "Dr X", "x@example.com", "0", true);
        expectRule("INV5", () -> new CostEstimate(1, a, p, 0));
        expectRule("INV5", () -> new CostEstimate(1, a, p, -1));
    }

    @Test
    public void inv6_courseNeedsAnAgreedEstimateOfTheSameAppointment() {
        Patient pat = patient();
        Appointment a = new Appointment(1, pat, new OnlineChannel("S1"), LocalDate.now());
        Appointment other = new Appointment(2, pat, new OnlineChannel("S2"), LocalDate.now());
        Practitioner p = new Surgeon(2, "Dr X", "x@example.com", "0", true);
        CostEstimate notAgreed = new CostEstimate(1, a, p, 100);
        expectRule("INV6", () -> new TreatmentCourse(1, a, notAgreed, pat));
        CostEstimate agreed = new CostEstimate(2, other, p, 100);
        agreed.markAgreed();
        expectRule("INV6", () -> new TreatmentCourse(2, a, agreed, pat)); // estimate belongs to another appointment
    }

    /** Builds a course with a valid estimate, only to set up the INV4 test. */
    private static class TreatmentCourseStub extends TreatmentCourse {
        TreatmentCourseStub(Appointment a) {
            super(1, a, agreedEstimateFor(a), a.getPatient());
        }

        private static CostEstimate agreedEstimateFor(Appointment a) {
            CostEstimate e = new CostEstimate(99, a, a.getPractitioners().get(0), 1);
            e.markAgreed();
            return e;
        }
    }
}