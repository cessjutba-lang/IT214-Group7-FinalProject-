// Guest
public class Guests {
    private int guestId;
    private String name;
    private String contact;
    private String email;
    private String address;

    public Guests(int guestId, String name, String contact, String email, String address) {
        this.guestId = guestId;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.address = address;
    }

    public void displayGuest() {
        System.out.println("Guest ID: " + guestId);
        System.out.println("Name: " + name);
        System.out.println("Contact: " + contact);
        System.out.println("Email: " + email);
        System.out.println("Address: " + address);
    }

    public static void main(String[] args) {
        Guests guest1 = new Guests(1, "Carla Nadela", "09123456789", "guest1@gmail.com", "Oroquieta City");
        guest1.displayGuest();
    }
}