import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private final String reservationId;
    private final String guestId;
    private String guestName;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String status;

    public Reservation(
        String reservationId,
        String guestId,
        String guestName,
        String roomNumber,
        LocalDate checkInDate,
        LocalDate checkOutDate
    ) {
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = "BOOKED";
    }

    public String getReservationId() { return reservationId; }
    public String getGuestId() { return guestId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getStatus() { return status; }

    public void setGuestName(String guestName) { this.guestName = guestName; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public void setStatus(String status) { this.status = status; }

    public long getTotalNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public boolean isOverlapping(LocalDate in, LocalDate out) {
        return in.isBefore(checkOutDate) && out.isAfter(checkInDate);
    }

    public void checkIn() { this.status = "CHECKED-IN"; }
    public void checkOut() { this.status = "CHECKED-OUT"; }
    public void cancelReservation() { this.status = "CANCELLED"; }

    @Override
    public String toString() {
        return "ID: " + reservationId + " | Guest: " + guestName + " | Room: " + roomNumber
                + " | In: " + checkInDate + " | Out: " + checkOutDate
                + " | Nights: " + getTotalNights() + " | Status: " + status;
    }
}