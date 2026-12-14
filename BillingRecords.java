import java.util.ArrayList;
import java.util.Scanner;

public class BillingRecords {
    private String billingId;
    private String reservationId;
    private String guestName;
    private String roomNumber;
    private int totalNights;
    private double roomRate;
    private String paymentMethod;
    private String paymentStatus;

    // Constructor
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

    // Getters
    public String getBillingId() { return billingId; }
    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public int getTotalNights() { return totalNights; }
    public double getRoomRate() { return roomRate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }

    // Total = Nights x Rate
    public double getTotalAmount() {
        return totalNights * roomRate;
    }

    // Mark as Paid
    public void markAsPaid() {
        paymentStatus = "PAID";
    }

    // Print Receipt
    public void printReceipt() {
        System.out.println("===== HOTEL RECEIPT =====");
        System.out.println("Billing ID: " + billingId);
        System.out.println("Reservation ID: " + reservationId);
        System.out.println("Guest: " + guestName);
        System.out.println("Room: " + roomNumber);
        System.out.println("Nights: " + totalNights);
        System.out.println("Rate: " + roomRate);
        System.out.println("Total: " + getTotalAmount());
        System.out.println("Payment: " + paymentMethod);
        System.out.println("Status: " + paymentStatus);
        System.out.println("========================");
    }

    // Display - para makita sa list
    public void display() {
        System.out.println(billingId + " | " + guestName + " | Room " + roomNumber + " | " + totalNights + " nights | Total: " + getTotalAmount() + " | " + paymentMethod + " | " + paymentStatus);
    }

    // --- MAIN - WALAY GUI, SA CONSOLE LANG ---
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<BillingRecords> billingList = new ArrayList<>();
        int counter = 1;

        while (true) {
            System.out.println("\n--- BILLING RECORDS ---");
            System.out.println("1. Add Billing");
            System.out.println("2. View All Billing");
            System.out.println("3. Mark as Paid");
            System.out.println("4. Print Receipt");
            System.out.println("5. Exit");
            System.out.print("Pilia: ");
            int choice = sc.nextInt();
            sc.nextLine(); // clear

            if (choice == 1) {
                System.out.print("Reservation ID: ");
                String resId = sc.nextLine();
                System.out.print("Guest Name: ");
                String name = sc.nextLine();
                System.out.print("Room Number: ");
                String room = sc.nextLine();
                System.out.print("Total Nights: ");
                int nights = sc.nextInt();
                System.out.print("Room Rate: ");
                double rate = sc.nextDouble();
                sc.nextLine();
                System.out.print("Payment Method (CASH/CARD/GCASH): ");
                String pay = sc.nextLine();

                String id = "B" + String.format("%03d", counter++);
                BillingRecords b = new BillingRecords(id, resId, name, room, nights, rate, pay);
                billingList.add(b);
                System.out.println("Billing Added Successfully! ID: " + id);

            } else if (choice == 2) {
                if (billingList.isEmpty()) {
                    System.out.println("[No billing records yet.]");
                } else {
                    for (BillingRecords b : billingList) {
                        b.display();
                    }
                }

            } else if (choice == 3) {
                System.out.print("Enter Billing ID (B001): ");
                String searchId = sc.nextLine();
                boolean found = false;
                for (BillingRecords b : billingList) {
                    if (b.getBillingId().equalsIgnoreCase(searchId)) {
                        b.markAsPaid();
                        System.out.println("Marked as PAID!");
                        found = true;
                    }
                }
                if (!found) System.out.println("Wala nakit-an!");

            } else if (choice == 4) {
                System.out.print("Enter Billing ID (B001): ");
                String searchId = sc.nextLine();
                boolean found = false;
                for (BillingRecords b : billingList) {
                    if (b.getBillingId().equalsIgnoreCase(searchId)) {
                        b.printReceipt();
                        found = true;
                    }
                }
                if (!found) System.out.println("Wala nakit-an!");

            } else if (choice == 5) {
                System.out.println("Bye, Carla!");
                break;
            } else {
                System.out.println("Sayop nga pilia!");
            }
        }
        sc.close();
    }
}