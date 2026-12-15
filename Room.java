public class Room {
    private String roomNumber;
    private String category;
    private double price;
    private String status;

    public Room(String roomNumber, String category, double price, String status) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.price = price;
        this.status = status;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRecordDetails() {
        return String.format(
            "Room %s [%s | PHP %.2f | %s]",
            roomNumber,
            category,
            price,
            status
        );
    }
}