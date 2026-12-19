public class BillingRecords {
    private final String billingId;
    private final String reservationId;
    private final String guestName;
    private final String roomNumber;
    private int totalNights;
    private double roomRate;
    private String paymentMethod;
    private String paymentStatus;

    public BillingRecords(String billingId, String reservationId, String guestName, String roomNumber, int totalNights, double roomRate, String paymentMethod) {
        this.billingId = billingId;
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.totalNights = totalNights;
        this.roomRate = roomRate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "UNPAID";
    }

    public String getBillingId() { return billingId; }
    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public int getTotalNights() { return totalNights; }
    public double getRoomRate() { return roomRate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }

    public void setTotalNights(int totalNights) { this.totalNights = totalNights; }
    public void setRoomRate(double roomRate) { this.roomRate = roomRate; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getTotalAmount() {
        return totalNights * roomRate;
    }

    public void markAsPaid() {
        paymentStatus = "PAID";
    }

    public String getReceipt() {
        return """
               ===== HOTEL RECEIPT =====
               Billing ID: %s
               Reservation ID: %s
               Guest: %s
               Room: %s
               Nights: %d
               Rate: %.2f
               Total: %.2f
               Payment: %s
               Status: %s
               ========================""".formatted(
                billingId,
                reservationId,
                guestName,
                roomNumber,
                totalNights,
                roomRate,
                getTotalAmount(),
                paymentMethod,
                paymentStatus
        );
    }

    @Override
    public String toString() {
        return "ID: " + billingId + " | Guest: " + guestName + " | Room: " + roomNumber +
               " | Nights: " + totalNights + " | Total: " + getTotalAmount() + " | Status: " + paymentStatus;
    }
}