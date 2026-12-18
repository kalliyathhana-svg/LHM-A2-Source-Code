package lhm;

public class Consultant extends Practitioner {
    public Consultant(int id, String name, String email, String phone, boolean available) {
        super(id, name, email, phone, "Consultant", available);
    }

    @Override
    public double estimateCost(Appointment appointment) {
        return appointment.isComplex() ? 500.0 : 300.0;
    }
}