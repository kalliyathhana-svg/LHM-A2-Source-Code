package lhm;

/** The states an appointment moves through during the use case. */
public final class AppointmentStatus {
    public static final String PENDING = "PENDING";
    public static final String ALLOCATED = "ALLOCATED";
    public static final String ESTIMATED = "ESTIMATED";
    public static final String AGREED = "AGREED";
    public static final String COURSE_CREATED = "COURSE_CREATED";
    public static final String CLOSED = "CLOSED";

    private AppointmentStatus() {
    }
}