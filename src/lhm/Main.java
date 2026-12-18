package lhm;

/** Console demo of the use case. No GUI is needed for this assignment. */
public class Main {
    public static void main(String[] args) {
        LHMSystem system = new LHMSystem();
        SeedData.load(system);

        System.out.println("=== Scenario 1: complex treatment, online request, patient agrees ===");
        Patient aisha = system.findPatient(SeedData.PATIENT_WITH_ALLERGIES);
        Appointment a1 = aisha.requestAppointment(system, "online");
        System.out.println("Appointment " + a1.getAppointmentId() + " created for " + aisha.getName()
                + " via " + a1.getChannel() + ", status " + a1.getStatus());
        system.retrieveMedicalHistory(aisha.getPersonId()).print();
        Practitioner main = system.allocatePractitioner(a1.getAppointmentId());
        System.out.println("Allocated: " + main.getName() + " (" + main.getSpecialisation() + ")");
        a1.markComplex();
        system.allocateAdditionalPractitioners(a1.getAppointmentId());
        main.reviewMedicalHistory(aisha.getMedicalHistory());
        System.out.println("Allergies found: " + main.checkAllergies(aisha.getMedicalHistory()));
        CostEstimate e1 = system.recordCostEstimate(a1.getAppointmentId(), main.estimateCost(a1));
        System.out.println("Estimate " + e1.getEstimateId() + " = " + e1.getAmount());
        aisha.agreeToEstimate(system, e1.getEstimateId());
        TreatmentCourse c1 = system.createTreatmentCourse(a1.getAppointmentId());
        System.out.println("Treatment course " + c1.getCourseId() + " is " + c1.getStatus() + " since "
                + c1.getStartDate() + ", appointment status " + a1.getStatus());
        System.out.print("Practitioners on the appointment: ");
        a1.getPractitioners().forEach(p -> System.out.print(p.getName() + "; "));
        System.out.println();

        System.out.println();
        System.out.println("=== Scenario 2: walk-in treatment appointment, patient declines ===");
        Appointment a2 = system.requestTreatmentAppointment(SeedData.PATIENT_WITHOUT_ALLERGIES, "walkin", "Knee pain");
        System.out.println("Appointment " + a2.getAppointmentId() + " via " + a2.getChannel());
        Practitioner p2 = system.allocatePractitioner(a2.getAppointmentId());
        CostEstimate e2 = system.recordCostEstimate(a2.getAppointmentId(), p2.estimateCost(a2));
        System.out.println("Estimate " + e2.getEstimateId() + " = " + e2.getAmount());
        system.declineEstimate(e2.getEstimateId());
        System.out.println("Patient declined, status " + a2.getStatus() + ", treatment course created: "
                + (a2.getTreatmentCourse() != null));

        System.out.println();
        System.out.println("=== Scenario 3: breaking a business rule ===");
        try {
            system.createTreatmentCourse(a2.getAppointmentId());
        } catch (ConstraintViolationException ex) {
            System.out.println("Rejected by rule " + ex.getRuleId() + ": " + ex.getMessage());
        }
        System.out.println("Treatment courses in the system: " + system.listTreatmentCourses().size());
    }
}