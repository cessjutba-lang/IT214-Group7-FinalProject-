public class Guest {
    private int guestId;
    private String name;
    private String contact;
    private String email;
    private String address;

    public Guest(int guestId, String name, String contact, String email, String address) {
        this.guestId = guestId;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.address = address;
    }

    public int getGuestId() { return guestId; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }

    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }

    public String getInfo() {
        return "Guest ID: " + guestId + "\n" +
               "Name: " + name + "\n" +
               "Contact: " + contact + "\n" +
               "Email: " + email + "\n" +
               "Address: " + address + "\n";
    }
}