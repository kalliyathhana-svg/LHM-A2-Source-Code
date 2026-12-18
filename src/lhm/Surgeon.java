package lhm;

public class Surgeon extends Practitioner {
    public Surgeon(int id, String name, String email, String phone, boolean available) {
        super(id, name, email, phone, "Surgeon", available);
    }

    @Override
    public double estimateCost(Appointment appointment) {
        return appointment.isComplex() ? 2000.0 : 1200.0;
    }
}