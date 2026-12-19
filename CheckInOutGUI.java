import java.awt.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CheckInOutGUI extends JFrame {

    private final JTextField txtId, txtReservationID, txtGuestName, txtRoomNumber;
    private final JComboBox<String> cmbStatus;
    private final JTable table;
    private final DefaultTableModel model;

    public CheckInOutGUI() {
        setTitle("Check-In / Check-Out Management");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtId = new JTextField();
        txtReservationID = new JTextField();
        txtGuestName = new JTextField();
        txtRoomNumber = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"CHECKED-IN", "CHECKED-OUT"});

        form.add(new JLabel("Record ID:"));
        form.add(txtId);
        form.add(new JLabel("Reservation ID:"));
        form.add(txtReservationID);
        form.add(new JLabel("Guest Name:"));
        form.add(txtGuestName);
        form.add(new JLabel("Room Number:"));
        form.add(txtRoomNumber);
        form.add(new JLabel("Status:"));
        form.add(cmbStatus);

        JButton btnCheckIn = new JButton("Check In");
        JButton btnCheckOut = new JButton("Check Out");
        JButton btnClear = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(btnCheckIn);
        buttons.add(btnCheckOut);
        buttons.add(btnClear);

        model = new DefaultTableModel(
            new String[]{"ID", "Reservation ID", "Guest Name", "Room", "Check-In Time", "Check-Out Time", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        btnCheckIn.addActionListener(e -> checkIn());
        btnCheckOut.addActionListener(e -> checkOut());
        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRow();
        });

        loadRecords();
    }

    private String nowTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private void loadRecords() {
        model.setRowCount(0);

        String sql = "SELECT * FROM check_in_out";

        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id"),
                    rs.getString("reservation_id"),
                    rs.getString("guest_name"),
                    rs.getString("room_number"),
                    rs.getString("check_in_time"),
                    rs.getString("check_out_time"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void checkIn() {
        String id = txtId.getText().trim();
        String resId = txtReservationID.getText().trim();
        String guest = txtGuestName.getText().trim();
        String room = txtRoomNumber.getText().trim();

        if (id.isEmpty() || resId.isEmpty() || guest.isEmpty() || room.isEmpty()) {
            showError("Please fill in all fields.");
            return;
        }

        String insertSql = "INSERT INTO check_in_out " +
            "(id, reservation_id, guest_name, room_number, check_in_time, check_out_time, status) " +
            "VALUES (?, ?, ?, ?, ?, NULL, 'CHECKED-IN')";
        String updateRoomSql = "UPDATE rooms SET status='OCCUPIED' WHERE room_number=?";

        try (Connection con = TestConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql);
             PreparedStatement psRoom = con.prepareStatement(updateRoomSql)) {

            ps.setString(1, id);
            ps.setString(2, resId);
            ps.setString(3, guest);
            ps.setString(4, room);
            ps.setString(5, nowTimestamp());
            ps.executeUpdate();

            psRoom.setString(1, room);
            psRoom.executeUpdate();

            loadRecords();
            clearFields();
            JOptionPane.showMessageDialog(this, "Guest checked in successfully.");

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void checkOut() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a record to check out.");
            return;
        }

        String id = model.getValueAt(row, 0).toString();
        String room = model.getValueAt(row, 3).toString();

        String updateSql = "UPDATE check_in_out SET check_out_time=?, status='CHECKED-OUT' WHERE id=?";
        String updateRoomSql = "UPDATE rooms SET status='AVAILABLE' WHERE room_number=?";

        try (Connection con = TestConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql);
             PreparedStatement psRoom = con.prepareStatement(updateRoomSql)) {

            ps.setString(1, nowTimestamp());
            ps.setString(2, id);
            ps.executeUpdate();

            psRoom.setString(1, room);
            psRoom.executeUpdate();

            loadRecords();
            clearFields();
            JOptionPane.showMessageDialog(this, "Guest checked out successfully.");

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void loadSelectedRow() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            txtId.setText(model.getValueAt(row, 0).toString());
            txtReservationID.setText(model.getValueAt(row, 1).toString());
            txtGuestName.setText(model.getValueAt(row, 2).toString());
            txtRoomNumber.setText(model.getValueAt(row, 3).toString());
            cmbStatus.setSelectedItem(model.getValueAt(row, 6).toString());
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtReservationID.setText("");
        txtGuestName.setText("");
        txtRoomNumber.setText("");
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CheckInOutGUI().setVisible(true));
    }
}