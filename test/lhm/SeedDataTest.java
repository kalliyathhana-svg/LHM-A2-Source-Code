package lhm;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Checks that the seed (test) data is what the other tests expect. */
public class SeedDataTest {

    @Test
    public void seedDataCreatesPatientsAndPractitioners() {
        LHMSystem system = new LHMSystem();
        SeedData.load(system);
        assertEquals(3, system.getPatientCount());
        assertEquals(4, system.getPractitioners().size());
    }

    @Test
    public void seedDataHasAllergyAndNoAllergyPatientsAndAnUnavailablePractitioner() {
        LHMSystem system = new LHMSystem();
        SeedData.load(system);
        assertFalse(system.retrieveMedicalHistory(SeedData.PATIENT_WITH_ALLERGIES).getAllergies().isEmpty());
        assertTrue(system.retrieveMedicalHistory(SeedData.PATIENT_WITHOUT_ALLERGIES).getAllergies().isEmpty());
        assertTrue(system.getPractitioners().stream().anyMatch(p -> !p.isAvailable()));
    }
}