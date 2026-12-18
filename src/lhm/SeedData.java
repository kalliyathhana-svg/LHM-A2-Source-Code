package lhm;

import java.time.LocalDate;
import java.util.List;

/** Seed (test) data used by the demo and by the unit tests. */
public final class SeedData {
    public static final int PATIENT_WITH_ALLERGIES = 1;
    public static final int PATIENT_WITHOUT_ALLERGIES = 2;
    public static final int NEW_PATIENT = 3;

    private SeedData() {
    }

    public static void load(LHMSystem system) {
        system.registerPatient(new Patient(1, "Aisha Rahman", "aisha.rahman@example.com", "0700 111 111",
                "12 Baker Street, London", LocalDate.of(1988, 4, 12),
                new MedicalHistory(101, List.of("Penicillin", "Latex"), List.of("Appendectomy 2015"))));
        system.registerPatient(new Patient(2, "John Smith", "john.smith@example.com", "0700 222 222",
                "5 Kings Road, London", LocalDate.of(1975, 9, 30),
                new MedicalHistory(102, List.of(), List.of("Flu vaccination 2024"))));
        system.registerPatient(new Patient(3, "Maria Lopez", "maria.lopez@example.com", "0700 333 333",
                "27 Oxford Street, London", LocalDate.of(1999, 1, 21),
                new MedicalHistory(103, List.of(), List.of())));

        system.registerPractitioner(new Surgeon(11, "Dr Omar Khalid", "omar.khalid@lhm.example", "0800 111", true));
        system.registerPractitioner(new Consultant(12, "Dr Sara Ali", "sara.ali@lhm.example", "0800 222", true));
        system.registerPractitioner(new Surgeon(13, "Dr Peter Brown", "peter.brown@lhm.example", "0800 333", false));
        system.registerPractitioner(new Practitioner(14, "Dr Lina Haddad", "lina.haddad@lhm.example", "0800 444",
                "General practitioner", true));
    }
}