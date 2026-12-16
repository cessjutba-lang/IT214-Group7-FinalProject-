public class Guest {
    private String guestId;
    private String fullName;
    private String contactNumber;
    private String email;
    private String address;

    public Guest(String guestId, String fullName, String contactNumber, String email, String address) {
        this.guestId = guestId;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.email = email;
        this.address = address;
    }

    public String getGuestId() { return guestId; }
    public String getFullName() { return fullName; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }

    public boolean isValidEmail() {
        return email != null && email.contains("@") && email.contains(".");
    }

    public boolean isValidContact() {
        return contactNumber != null && contactNumber.length() >= 11;
    }

    @Override
    public String toString() {
        return "ID: " + guestId + " | Name: " + fullName + " | Contact: " + contactNumber +
               " | Email: " + email + " | Address: " + address;
    }
}