package railway;

/** One seat in a booking, with its journey segment persisted for overlap checks. */
public class Reservation {
    private final String id, passengerId, scheduleId, seatNumber;
    private final String fromStation, toStation, bookingGroupId;
    private final double fare;
    private String status;

    /** Compatibility constructor for legacy full-route reservations. */
    public Reservation(String id, String passengerId, String scheduleId,
                       String seatNumber, double fare, String status) {
        this(id, passengerId, scheduleId, seatNumber, fare, status, "", "", id);
    }

    public Reservation(String id, String passengerId, String scheduleId, String seatNumber,
                       double fare, String status, String fromStation, String toStation,
                       String bookingGroupId) {
        this.id = id;
        this.passengerId = passengerId;
        this.scheduleId = scheduleId;
        this.seatNumber = seatNumber;
        this.fare = fare;
        this.status = status;
        this.fromStation = fromStation == null ? "" : fromStation;
        this.toStation = toStation == null ? "" : toStation;
        this.bookingGroupId = bookingGroupId == null || bookingGroupId.isEmpty() ? id : bookingGroupId;
    }

    public String getId() { return id; }
    public String getPassengerId() { return passengerId; }
    public String getScheduleId() { return scheduleId; }
    public String getSeatNumber() { return seatNumber; }
    public double getFare() { return fare; }
    public String getStatus() { return status; }
    public String getFromStation() { return fromStation; }
    public String getToStation() { return toStation; }
    public String getBookingGroupId() { return bookingGroupId; }
    public void cancel() { status = "CANCELLED"; }

    public String toFileLine() {
        return String.join("|", id, passengerId, scheduleId, seatNumber, String.valueOf(fare), status,
                Train.enc(fromStation), Train.enc(toStation), Train.enc(bookingGroupId));
    }

    public static Reservation fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 6) throw new IllegalArgumentException("Invalid reservation row.");
        String seat = p[3];
        // Migrate legacy numeric seat numbers to the four-coach layout.
        if (seat.matches("\\d+")) {
            int oldNumber = Integer.parseInt(seat);
            if (oldNumber >= 1 && oldNumber <= 50) seat = "AC1-" + String.format("%02d", oldNumber);
            else if (oldNumber <= 100) seat = "AC2-" + String.format("%02d", oldNumber - 50);
            else if (oldNumber <= 150) seat = "NAC1-" + String.format("%02d", oldNumber - 100);
            else if (oldNumber <= 200) seat = "NAC2-" + String.format("%02d", oldNumber - 150);
        }
        String from = p.length > 6 ? Train.dec(p[6]) : "";
        String to = p.length > 7 ? Train.dec(p[7]) : "";
        String group = p.length > 8 ? Train.dec(p[8]) : p[0];
        return new Reservation(p[0], p[1], p[2], seat,
                Double.parseDouble(p[4]), p[5], from, to, group);
    }
}
