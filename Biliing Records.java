//Billing Records
public class Billing {
    private String billingId;
    private String reservationId;
    private String guestName;
    private String roomNumber;
    private int totalNights;
    private double roomRate; 
    private double totalAmount;
    private String paymentStatus; 
    private String paymentMethod; 

    public Billing(String billingId, String reservationId, String guestName,
                   String roomNumber, int totalNights, double roomRate) {
        this.billingId = billingId;
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.totalNights = totalNights;
        this.roomRate = roomRate;
        this.totalAmount = calculateTotal();
        this.paymentStatus = "UNPAID";
        this.paymentMethod = "CASH";
    }

    
    public String getBillingId() { return billingId; }
    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public int getTotalNights() { return totalNights; }
    public double getRoomRate() { return roomRate; }
    public double getTotalAmount() { return totalAmount; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }

    
    public double calculateTotal() {
        return totalNights * roomRate;
    }

    
    public void markAsPaid(String paymentMethod) {
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "PAID";
        System.out.println("Billing " + billingId + " PAID via " + paymentMethod);
    }

    
    public void printReceipt() {
        System.out.println("========== BILLING RECEIPT ==========");
        System.out.println("Billing ID: " + billingId);
        System.out.println("Reservation ID: " + reservationId);
        System.out.println("Guest: " + guestName);
        System.out.println("Room: " + roomNumber);
        System.out.println("Nights: " + totalNights + " x " + roomRate + " = " + totalAmount);
        System.out.println("Payment: " + paymentMethod + " - " + paymentStatus);
        System.out.println("=====================================");
    }

    @Override
    public String toString() {
        return "Billing ID: " + billingId +
               " | Reservation: " + reservationId +
               " | Guest: " + guestName +
               " | Room: " + roomNumber +
               " | Total: " + totalAmount +
               " | Status: " + paymentStatus;
    }

    
    public static void main(String[] args) {
        Billing b1 = new Billing("B001", "R001", "Rezali", "101", 2, 1500.0);
        System.out.println(b1);
        b1.markAsPaid("GCASH");
        b1.printReceipt();
    }
}