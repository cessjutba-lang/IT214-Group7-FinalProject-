
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

public class Hotel extends JFrame {

    private JTextField nameField, contactField, roomField;
    private JComboBox<String> roomTypeBox;
    private JTable guestTable;
    private DefaultTableModel tableModel;

    private ArrayList<Guest> guests = new ArrayList<>();

    private final int[] roomNumbers = {101, 102, 103, 104, 105};
    private final String[] roomTypes = {
        "Single", "Double", "Deluxe", "Suite", "Family"
    };

    private final double[] roomRates = {
        1000, 1500, 2500, 4000, 3000
    };

    public Hotel() {

        setTitle("Hotel Check-In and Check-Out System");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel title = new JLabel(
            "HOTEL MANAGEMENT SYSTEM",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 55, 80));

        mainPanel.add(title, BorderLayout.NORTH);

        // Guest Information Panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Guest Information")
        );

        nameField = new JTextField();
        contactField = new JTextField();
        roomField = new JTextField();

        roomField.setEditable(false);

        roomTypeBox = new JComboBox<>(roomTypes);

        formPanel.add(new JLabel("Guest Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Contact Number:"));
        formPanel.add(contactField);

        formPanel.add(new JLabel("Room Type:"));
        formPanel.add(roomTypeBox);

        formPanel.add(new JLabel("Room Number:"));
        formPanel.add(roomField);

        JButton roomButton = new JButton("Assign Room");
        formPanel.add(roomButton);
        formPanel.add(new JLabel(""));

        roomButton.addActionListener(e -> assignRoom());

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton checkInButton = new JButton("CHECK IN");
        JButton checkOutButton = new JButton("CHECK OUT");
        JButton clearButton = new JButton("CLEAR");
        JButton exitButton = new JButton("EXIT");

        buttonPanel.add(checkInButton);
        buttonPanel.add(checkOutButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(exitButton);

        checkInButton.addActionListener(e -> checkIn());
        checkOutButton.addActionListener(e -> checkOut());
        clearButton.addActionListener(e -> clearFields());
        exitButton.addActionListener(e -> System.exit(0));

        // Guest Table
        String[] columns = {
            "Guest Name",
            "Contact",
            "Room",
            "Room Type",
            "Check-In",
            "Check-Out",
            "Total Bill",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        guestTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(guestTable);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        centerPanel.add(scrollPane, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    // Assign Available Room
    private void assignRoom() {

        int selectedType = roomTypeBox.getSelectedIndex();

        for (int i = 0; i < roomNumbers.length; i++) {

            if (i == selectedType) {

                boolean occupied = false;

                for (Guest guest : guests) {

                    if (guest.roomNumber == roomNumbers[i]
                            && guest.status.equals("Checked In")) {
                        occupied = true;
                        break;
                    }
                }

                if (!occupied) {
                    roomField.setText(
                        String.valueOf(roomNumbers[i])
                    );
                    return;
                }
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "No available room for this room type!"
        );
    }

    // Check-In Function
    private void checkIn() {

        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String roomText = roomField.getText();

        if (name.isEmpty() || contact.isEmpty()
                || roomText.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please complete all guest information!"
            );
            return;
        }

        int room = Integer.parseInt(roomText);

        for (Guest guest : guests) {

            if (guest.roomNumber == room
                    && guest.status.equals("Checked In")) {

                JOptionPane.showMessageDialog(
                    this,
                    "Room is already occupied!"
                );
                return;
            }
        }

        int typeIndex = roomTypeBox.getSelectedIndex();

        Guest guest = new Guest(
            name,
            contact,
            room,
            roomTypes[typeIndex],
            roomRates[typeIndex],
            LocalDate.now()
        );

        guests.add(guest);

        tableModel.addRow(new Object[] {
            guest.name,
            guest.contact,
            guest.roomNumber,
            guest.roomType,
            guest.checkInDate,
            "Not Yet",
            "Pending",
            guest.status
        });

        JOptionPane.showMessageDialog(
            this,
            "Guest successfully checked in!"
        );

        clearFields();
    }

    // Check-Out Function
    private void checkOut() {

        int selectedRow = guestTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a guest from the table!"
            );
            return;
        }

        Guest guest = guests.get(selectedRow);

        if (guest.status.equals("Checked Out")) {

            JOptionPane.showMessageDialog(
                this,
                "Guest has already checked out!"
            );
            return;
        }

        LocalDate checkOutDate = LocalDate.now();

        long days = ChronoUnit.DAYS.between(
            guest.checkInDate,
            checkOutDate
        );

        // Minimum one-day charge
        if (days < 1) {
            days = 1;
        }

        double totalBill = days * guest.roomRate;

        guest.status = "Checked Out";

        tableModel.setValueAt(
            checkOutDate, selectedRow, 5
        );

        tableModel.setValueAt(
            String.format("PHP %.2f", totalBill),
            selectedRow, 6
        );

        tableModel.setValueAt(
            guest.status, selectedRow, 7
        );

        JOptionPane.showMessageDialog(
            this,
            "CHECK-OUT SUCCESSFUL!\n\n" +
            "Guest: " + guest.name +
            "\nRoom: " + guest.roomNumber +
            "\nDays Stayed: " + days +
            "\nRoom Rate: PHP " + guest.roomRate +
            "\nTotal Bill: PHP " + totalBill
        );
    }

    // Clear Input Fields
    private void clearFields() {

        nameField.setText("");
        contactField.setText("");
        roomField.setText("");
        roomTypeBox.setSelectedIndex(0);
    }

    // Guest Class
    static class Guest {

        String name;
        String contact;
        int roomNumber;
        String roomType;
        double roomRate;
        LocalDate checkInDate;
        String status;

        Guest(
            String name,
            String contact,
            int roomNumber,
            String roomType,
            double roomRate,
            LocalDate checkInDate
        ) {

            this.name = name;
            this.contact = contact;
            this.roomNumber = roomNumber;
            this.roomType = roomType;
            this.roomRate = roomRate;
            this.checkInDate = checkInDate;
            this.status = "Checked In";
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Hotel().setVisible(true);
        });
    }
}