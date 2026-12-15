import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReservationGUI extends JFrame {
    private JTextField txtGuestName, txtRoom, txtCheckIn, txtCheckOut, txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private ArrayList<Reservations> list = new ArrayList<>();
    private int counter = 1;

    public ReservationGUI() {
        setTitle("Reservations - Hotel System (CRUD)");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtGuestName = new JTextField();
        txtRoom = new JTextField();
        txtCheckIn = new JTextField("2026-12-15");
        txtCheckOut = new JTextField("2026-12-17");
        inputPanel.add(new JLabel("Guest Name:")); inputPanel.add(txtGuestName);
        inputPanel.add(new JLabel("Room Number:")); inputPanel.add(txtRoom);
        inputPanel.add(new JLabel("Check-In (YYYY-MM-DD):")); inputPanel.add(txtCheckIn);
        inputPanel.add(new JLabel("Check-Out (YYYY-MM-DD):")); inputPanel.add(txtCheckOut);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));
        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search Guest / Room:")); searchPanel.add(txtSearch); searchPanel.add(btnSearch); searchPanel.add(btnShowAll);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton btnCreate = new JButton("Create");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnCheckIn = new JButton("Check-In");
        JButton btnCheckOut = new JButton("Check-Out");
        JButton btnCancel = new JButton("Cancel");
        JButton btnClear = new JButton("Clear");
        btnCreate.setBackground(new Color(0, 153, 76)); btnCreate.setForeground(Color.WHITE);
        btnUpdate.setBackground(new Color(0, 102, 204)); btnUpdate.setForeground(Color.WHITE);
        btnDelete.setBackground(Color.RED); btnDelete.setForeground(Color.WHITE);
        buttonPanel.add(btnCreate); buttonPanel.add(btnUpdate); buttonPanel.add(btnDelete);
        buttonPanel.add(btnCheckIn); buttonPanel.add(btnCheckOut); buttonPanel.add(btnCancel); buttonPanel.add(btnClear);

        String[] columns = {"ID", "Guest", "Room", "Check-In", "Check-Out", "Nights", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // ===== CREATE - FIXED! DILI NA MO-AMBAK KUNG SAYOP! =====
        btnCreate.addActionListener(e -> {
            try {
                if (txtGuestName.getText().trim().isEmpty() || txtRoom.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Fill in Guest Name and Room!");
                    return;
                }
                LocalDate in = LocalDate.parse(txtCheckIn.getText().trim());
                LocalDate out = LocalDate.parse(txtCheckOut.getText().trim());
                if (!out.isAfter(in)) {
                    JOptionPane.showMessageDialog(this, "Check-Out dapat human sa Check-In!");
                    return;
                }
                for (Reservations r : list) {
                    if (r.getRoomNumber().equals(txtRoom.getText().trim()) && !r.getStatus().equals("CANCELLED") && r.isOverlapping(in, out)) {
                        JOptionPane.showMessageDialog(this, "Room " + txtRoom.getText() + " is already booked on those dates!");
                        return;
                    }
                }
                // DIRI RA MO-INCREMENT KUNG SAKTO NA TANAN!
                String id = "R" + String.format("%03d", counter++);
                Reservations r = new Reservations(id, "G001", txtGuestName.getText().trim(), txtRoom.getText().trim(), in, out);
                list.add(r);
                refreshTable();
                clearFields();
                JOptionPane.showMessageDialog(this, "Created! ID: " + id);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Sayop ang date! Gamita YYYY-MM-DD");
            }
        });

        // ===== UPDATE - DILI MO-AMBAK! MAGPABILIN ANG DAAN NGA ID! =====
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka reservation sa table!");
                return;
            }
            try {
                Reservations r = list.get(row);
                String oldId = r.getReservationId();
                r.setGuestName(txtGuestName.getText().trim());
                r.setRoomNumber(txtRoom.getText().trim());
                r.setCheckInDate(LocalDate.parse(txtCheckIn.getText().trim()));
                r.setCheckOutDate(LocalDate.parse(txtCheckOut.getText().trim()));
                refreshTable();
                clearFields();
                JOptionPane.showMessageDialog(this, "Updated! ID nagpabilin: " + oldId);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Sayop ang date! Gamita YYYY-MM-DD");
            }
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka reservation sa table!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this reservation?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Reservations r = list.get(row);
                list.remove(row);
                refreshTable();
                clearFields();
                JOptionPane.showMessageDialog(this, "Deleted! ID: " + r.getReservationId());
            }
        });

        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText().trim().toLowerCase();
            if (keyword.isEmpty()) { refreshTable(); return; }
            model.setRowCount(0);
            for (Reservations r : list) {
                if (r.getGuestName().toLowerCase().contains(keyword) || r.getRoomNumber().toLowerCase().contains(keyword) || r.getReservationId().toLowerCase().contains(keyword)) {
                    model.addRow(new Object[]{r.getReservationId(), r.getGuestName(), r.getRoomNumber(), r.getCheckInDate(), r.getCheckOutDate(), r.getTotalNights(), r.getStatus()});
                }
            }
        });

        btnShowAll.addActionListener(e -> { txtSearch.setText(""); refreshTable(); });
        btnCheckIn.addActionListener(e -> updateStatus("CHECKED-IN"));
        btnCheckOut.addActionListener(e -> updateStatus("CHECKED-OUT"));
        btnCancel.addActionListener(e -> updateStatus("CANCELLED"));
        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtGuestName.setText(String.valueOf(model.getValueAt(row, 1)));
                txtRoom.setText(String.valueOf(model.getValueAt(row, 2)));
                txtCheckIn.setText(String.valueOf(model.getValueAt(row, 3)));
                txtCheckOut.setText(String.valueOf(model.getValueAt(row, 4)));
            }
        });
    }

    private void updateStatus(String action) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Pilia sa usa ka reservation sa table!"); return; }
        Reservations r = list.get(row);
        if (action.equals("CHECKED-IN")) r.checkIn();
        if (action.equals("CHECKED-OUT")) r.checkOut();
        if (action.equals("CANCELLED")) r.cancelReservation();
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Reservations r : list) {
            model.addRow(new Object[]{r.getReservationId(), r.getGuestName(), r.getRoomNumber(), r.getCheckInDate(), r.getCheckOutDate(), r.getTotalNights(), r.getStatus()});
        }
    }

    private void clearFields() {
        txtGuestName.setText("");
        txtRoom.setText("");
        txtCheckIn.setText("2026-12-15");
        txtCheckOut.setText("2026-12-17");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReservationGUI().setVisible(true));
    }
}

class Reservations {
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
        this.status = "BOOKED";
    }

    public String getReservationId() { return reservationId; }
    public String getGuestId() { return guestId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public String getStatus() { return status; }
    public long getTotalNights() { return java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate); }
    public void setGuestName(String guestName) { this.guestName = guestName; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public void setCheckInDate(LocalDate checkInDate) { this.checkInDate = checkInDate; }
    public void setCheckOutDate(LocalDate checkOutDate) { this.checkOutDate = checkOutDate; }
    public boolean isOverlapping(LocalDate in, LocalDate out) {
        return in.isBefore(checkOutDate) && out.isAfter(checkInDate);
    }
    public void checkIn() { this.status = "CHECKED-IN"; }
    public void checkOut() { this.status = "CHECKED-OUT"; }
    public void cancelReservation() { this.status = "CANCELLED"; }
}