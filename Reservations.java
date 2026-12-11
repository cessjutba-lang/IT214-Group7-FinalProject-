import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservations {
    private String reservationId;
    private String guestId;
    private String guestName;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String status;

    public Reservations(String reservationId, String guestId, String guestName, String roomNumber, LocalDate checkInDate, LocalDate checkOutDate) {
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = "CONFIRMED";
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getGuestId() {
        return guestId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public long getTotalNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    public boolean isOverlapping(LocalDate newCheckIn, LocalDate newCheckOut) {
        return newCheckIn.isBefore(checkOutDate) && newCheckOut.isAfter(checkInDate);
    }

    public void cancelReservation() {
        this.status = "CANCELLED";
        System.out.println("Reservation " + reservationId + " cancelled.");
    }

    public void checkIn() {
        this.status = "CHECKED-IN";
        System.out.println("Guest " + guestName + " checked in to Room " + roomNumber);
    }

    public void checkOut() {
        this.status = "CHECKED-OUT";
        System.out.println("Guest " + guestName + " checked out from Room " + roomNumber);
    }

    @Override
    public String toString() {
        return "Reservation ID: " + reservationId + " | Guest: " + guestName + " | Room: " + roomNumber + " | Check-in: " + checkInDate + " | Check-out: " + checkOutDate + " | Nights: " + getTotalNights() + " | Status: " + status;
    }

    public static void main(String[] args) {
        Reservations r1 = new Reservations("R001", "G001", "Rezali", "101", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 17));
        System.out.println(r1);
        r1.checkIn();
        System.out.println(r1);
    }
}