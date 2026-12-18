package lhm;

import java.util.HashSet;
import java.util.Set;

/** A member of the medical staff. Surgeon and Consultant are specialisations of it. */
public class Practitioner extends Person {
    private final String specialisation;
    private boolean available;
    private final Set<Integer> reviewedHistories = new HashSet<>();

    public Practitioner(int id, String name, String email, String phone, String specialisation, boolean available) {
        super(id, name, email, phone);
        this.specialisation = specialisation;
        this.available = available;
    }

    public String getSpecialisation() {
        return specialisation;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void reviewMedicalHistory(MedicalHistory history) {
        reviewedHistories.add(history.getHistoryId());
    }

    public boolean hasReviewed(MedicalHistory history) {
        return reviewedHistories.contains(history.getHistoryId());
    }

    /** Returns true when the patient has at least one allergy the practitioner must take into account. */
    public boolean checkAllergies(MedicalHistory history) {
        return !history.getAllergies().isEmpty();
    }

    /** Polymorphism: subclasses override this with their own price list. */
    public double estimateCost(Appointment appointment) {
        return appointment.isComplex() ? 150.0 : 100.0;
    }
}