package lhm;

import java.util.List;

/** A patient's medical history: allergies and previous treatments. */
public class MedicalHistory {
    private final int historyId;
    private final List<String> allergies;
    private final List<String> previousTreatments;

    public MedicalHistory(int historyId, List<String> allergies, List<String> previousTreatments) {
        this.historyId = historyId;
        this.allergies = List.copyOf(allergies);                 // defensive copy, unmodifiable
        this.previousTreatments = List.copyOf(previousTreatments);
    }

    public int getHistoryId() {
        return historyId;
    }

    public List<String> getAllergies() {
        return allergies;
    }

    public List<String> getPreviousTreatments() {
        return previousTreatments;
    }

    public String format() {
        return "History " + historyId
                + " | Allergies: " + (allergies.isEmpty() ? "none" : String.join(", ", allergies))
                + " | Previous treatments: " + (previousTreatments.isEmpty() ? "none" : String.join(", ", previousTreatments));
    }

    public void print() {
        System.out.println(format());
    }
}