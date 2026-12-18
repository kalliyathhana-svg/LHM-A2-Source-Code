package lhm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Before;
import org.junit.Test;

/** Tests for the use case through LHMSystem: the scenarios, and at least one test for each OCL rule. */
public class LHMSystemTest {
    private LHMSystem system;

    @Before
    public void setUp() {
        system = new LHMSystem();
        SeedData.load(system);
    }

    /** Runs the code and checks that it is rejected by the expected OCL rule. */
    private void expectRule(String ruleId, Runnable action) {
        try {
            action.run();
            fail("Expected rule " + ruleId + " to be violated");
        } catch (ConstraintViolationException e) {
            assertEquals(ruleId, e.getRuleId());
        }
    }

    private Appointment allocated() {
        Appointment a = system.requestAppointment(SeedData.PATIENT_WITH_ALLERGIES, "ONLINE");
        system.allocatePractitioner(a.getAppointmentId());
        return a;
    }

    // ------------------------------------------------------------ scenarios

    @Test
    public void mainScenario_patientAgrees_createsActiveTreatmentCourse() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 500.0);
        assertTrue(system.agreeToEstimate(e.getEstimateId()));
        TreatmentCourse c = system.createTreatmentCourse(a.getAppointmentId());

        assertEquals(TreatmentCourse.ACTIVE, c.getStatus());
        assertEquals(AppointmentStatus.COURSE_CREATED, a.getStatus());
        assertEquals(1, system.listTreatmentCourses().size());
        assertEquals(1, a.getPatient().getTreatmentCourses().size());
    }

    @Test
    public void alternativeScenario_patientDeclines_closesAppointmentWithoutCourse() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 500.0);
        system.declineEstimate(e.getEstimateId());

        assertEquals(AppointmentStatus.CLOSED, a.getStatus());
        assertNull(a.getTreatmentCourse());
        assertEquals(0, system.listTreatmentCourses().size());
    }

    @Test
    public void complexTreatment_allocatesAdditionalPractitioners() {
        Appointment a = allocated();
        a.markComplex();
        system.allocateAdditionalPractitioners(a.getAppointmentId());
        assertEquals(1 + LHMSystem.MAX_ADDITIONAL_PRACTITIONERS, a.getPractitioners().size());
    }

    @Test
    public void practitionerEstimateUsesTheAllocatedPractitionerType() {
        Appointment a = allocated();
        Practitioner main = a.getPractitioners().get(0);
        assertTrue(main instanceof Surgeon);
        assertEquals(1200.0, main.estimateCost(a), 0.001);
        a.markComplex();
        assertEquals(2000.0, main.estimateCost(a), 0.001);
    }

    @Test
    public void bothRequestChannelsWorkThroughTheBridge() {
        Appointment online = system.requestAppointment(SeedData.NEW_PATIENT, "online");
        Appointment walkIn = system.requestAppointment(SeedData.NEW_PATIENT, "WALKIN");
        assertTrue(online.getChannel() instanceof OnlineChannel);
        assertTrue(walkIn.getChannel() instanceof WalkInChannel);
        assertEquals(2, system.findPatient(SeedData.NEW_PATIENT).getAppointments().size());
    }

    @Test
    public void treatmentAppointment_isCreatedForAReason() {
        Appointment a = system.requestTreatmentAppointment(SeedData.PATIENT_WITHOUT_ALLERGIES, "walkin", "Knee pain");
        assertTrue(a instanceof TreatmentAppointment);
        assertEquals("Knee pain", ((TreatmentAppointment) a).getReasonForVisit());
    }

    @Test
    public void medicalHistoryIsRetrievedForThePatient() {
        MedicalHistory h = system.retrieveMedicalHistory(SeedData.PATIENT_WITH_ALLERGIES);
        assertNotNull(h);
        assertTrue(h.getAllergies().contains("Penicillin"));
        assertTrue(h.format().contains("Penicillin"));
    }

    @Test
    public void practitionerFlagsAllergies() {
        Practitioner p = system.getPractitioners().get(0);
        assertTrue(p.checkAllergies(system.retrieveMedicalHistory(SeedData.PATIENT_WITH_ALLERGIES)));
        assertFalse(p.checkAllergies(system.retrieveMedicalHistory(SeedData.PATIENT_WITHOUT_ALLERGIES)));
        p.reviewMedicalHistory(system.retrieveMedicalHistory(SeedData.PATIENT_WITH_ALLERGIES));
        assertTrue(p.hasReviewed(system.retrieveMedicalHistory(SeedData.PATIENT_WITH_ALLERGIES)));
    }

    // ------------------------------------------------------------ PRE1 / POST1

    @Test
    public void pre1_unknownPatientIsRejected() {
        expectRule("PRE1", () -> system.requestAppointment(999, "ONLINE"));
    }

    @Test
    public void pre1_invalidChannelIsRejected() {
        expectRule("PRE1", () -> system.requestAppointment(SeedData.PATIENT_WITH_ALLERGIES, "FAX"));
    }

    @Test
    public void post1_newAppointmentIsPendingAndStored() {
        Appointment a = system.requestAppointment(SeedData.PATIENT_WITH_ALLERGIES, "ONLINE");
        assertEquals(AppointmentStatus.PENDING, a.getStatus());
        assertEquals(a, system.findAppointment(a.getAppointmentId()));
    }

    // ------------------------------------------------------------ PRE2 / POST2

    @Test
    public void pre2_noAvailablePractitionerIsRejected() {
        system.getPractitioners().forEach(p -> p.setAvailable(false));
        Appointment a = system.requestAppointment(SeedData.PATIENT_WITH_ALLERGIES, "ONLINE");
        expectRule("PRE2", () -> system.allocatePractitioner(a.getAppointmentId()));
    }

    @Test
    public void pre2_allocatingTwiceIsRejected() {
        Appointment a = allocated();
        expectRule("PRE2", () -> system.allocatePractitioner(a.getAppointmentId()));
    }

    @Test
    public void post2_allocatedAppointmentHasAnAvailablePractitioner() {
        Appointment a = allocated();
        assertEquals(AppointmentStatus.ALLOCATED, a.getStatus());
        assertTrue(a.getPractitioners().size() >= 1);
        assertTrue(a.getPractitioners().stream().allMatch(Practitioner::isAvailable));
    }

    // ------------------------------------------------------------ PRE3 / POST3

    @Test
    public void pre3_additionalPractitionersOnlyForComplexTreatment() {
        Appointment a = allocated();
        expectRule("PRE3", () -> system.allocateAdditionalPractitioners(a.getAppointmentId()));
    }

    @Test
    public void post3_noPractitionerIsLost() {
        Appointment a = allocated();
        a.markComplex();
        int before = a.getPractitioners().size();
        system.allocateAdditionalPractitioners(a.getAppointmentId());
        assertTrue(a.getPractitioners().size() >= before);
    }

    // ------------------------------------------------------------ PRE4 / POST4

    @Test
    public void pre4_amountMustBePositive() {
        Appointment a = allocated();
        expectRule("PRE4", () -> system.recordCostEstimate(a.getAppointmentId(), 0));
        expectRule("PRE4", () -> system.recordCostEstimate(a.getAppointmentId(), -50));
    }

    @Test
    public void pre4_practitionerMustBeAllocatedFirst() {
        Appointment a = system.requestAppointment(SeedData.PATIENT_WITH_ALLERGIES, "ONLINE");
        expectRule("PRE4", () -> system.recordCostEstimate(a.getAppointmentId(), 100));
    }

    @Test
    public void pre4_onlyOneEstimatePerAppointment() {
        Appointment a = allocated();
        system.recordCostEstimate(a.getAppointmentId(), 100);
        expectRule("PRE4", () -> system.recordCostEstimate(a.getAppointmentId(), 200));
    }

    @Test
    public void post4_estimateIsLinkedAndPreparedByAnAllocatedPractitioner() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 750.0);
        assertEquals(750.0, e.getAmount(), 0.001);
        assertEquals(e, a.getCostEstimate());
        assertTrue(a.getPractitioners().contains(e.getPreparedBy()));
        assertEquals(AppointmentStatus.ESTIMATED, a.getStatus());
    }

    // ------------------------------------------------------------ PRE5 / POST5

    @Test
    public void pre5_unknownEstimateIsRejected() {
        expectRule("PRE5", () -> system.agreeToEstimate(123456));
    }

    @Test
    public void pre5_agreeingTwiceIsRejected() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.agreeToEstimate(e.getEstimateId());
        expectRule("PRE5", () -> system.agreeToEstimate(e.getEstimateId()));
    }

    @Test
    public void post5_agreedEstimateMovesAppointmentToAgreed() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.agreeToEstimate(e.getEstimateId());
        assertTrue(e.isAgreed());
        assertEquals(AppointmentStatus.AGREED, a.getStatus());
    }

    // ------------------------------------------------------------ PRE6 / POST6

    @Test
    public void pre6_courseNeedsAnAgreedEstimate() {
        Appointment a = allocated();
        system.recordCostEstimate(a.getAppointmentId(), 100);
        expectRule("PRE6", () -> system.createTreatmentCourse(a.getAppointmentId()));
    }

    @Test
    public void pre6_courseNeedsAnEstimateAtAll() {
        Appointment a = allocated();
        expectRule("PRE6", () -> system.createTreatmentCourse(a.getAppointmentId()));
    }

    @Test
    public void pre6_onlyOneCoursePerAppointment() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.agreeToEstimate(e.getEstimateId());
        system.createTreatmentCourse(a.getAppointmentId());
        expectRule("PRE6", () -> system.createTreatmentCourse(a.getAppointmentId()));
    }

    @Test
    public void post6_courseIsLinkedAndActive() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.agreeToEstimate(e.getEstimateId());
        TreatmentCourse c = system.createTreatmentCourse(a.getAppointmentId());
        assertEquals(a, c.getAppointment());
        assertEquals(c, a.getTreatmentCourse());
        assertEquals(e, c.getCostEstimate());
        assertNotNull(c.getStartDate());
    }

    // ------------------------------------------------------------ PRE7 / POST7

    @Test
    public void pre7_agreedEstimateCannotBeDeclined() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.agreeToEstimate(e.getEstimateId());
        expectRule("PRE7", () -> system.declineEstimate(e.getEstimateId()));
    }

    @Test
    public void pre7_unknownEstimateIsRejected() {
        expectRule("PRE7", () -> system.declineEstimate(424242));
    }

    @Test
    public void post7_declinedAppointmentIsClosed() {
        Appointment a = allocated();
        CostEstimate e = system.recordCostEstimate(a.getAppointmentId(), 100);
        system.declineEstimate(e.getEstimateId());
        assertEquals(AppointmentStatus.CLOSED, a.getStatus());
    }

    // ------------------------------------------------------------ lookups

    @Test(expected = IllegalArgumentException.class)
    public void unknownAppointmentIsRejected() {
        system.findAppointment(1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownPatientIsRejectedOnLookup() {
        system.findPatient(999);
    }
}