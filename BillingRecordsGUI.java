import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BillingRecordsGUI extends JFrame {

    private final JTextField txtBillingID, txtReservationID, txtGuestName;
    private final JTextField txtRoom, txtNights, txtRate;
    private final JComboBox<String> cmbPayment;
    private final JTable table;
    private final DefaultTableModel model;

    public BillingRecordsGUI() {
        setTitle("Billing Records Management");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));

        txtBillingID = new JTextField();
        txtReservationID = new JTextField();
        txtGuestName = new JTextField();
        txtRoom = new JTextField();
        txtNights = new JTextField();
        txtRate = new JTextField();
        cmbPayment = new JComboBox<>(new String[]{
            "Cash", "Credit Card", "Debit Card", "GCash"
        });

        form.add(new JLabel("Billing ID:"));
        form.add(txtBillingID);
        form.add(new JLabel("Reservation ID:"));
        form.add(txtReservationID);
        form.add(new JLabel("Guest Name:"));
        form.add(txtGuestName);
        form.add(new JLabel("Room Number:"));
        form.add(txtRoom);
        form.add(new JLabel("Total Nights:"));
        form.add(txtNights);
        form.add(new JLabel("Room Rate:"));
        form.add(txtRate);
        form.add(new JLabel("Payment Method:"));
        form.add(cmbPayment);

        JButton add = new JButton("Add Billing");
        JButton paid = new JButton("Mark as Paid");
        JButton receipt = new JButton("Print Receipt");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(paid);
        buttons.add(receipt);
        buttons.add(clear);

        model = new DefaultTableModel(
            new String[]{
                "Billing ID", "Reservation ID", "Guest Name",
                "Room", "Nights", "Rate", "Total",
                "Payment Method", "Status"
            }, 0
        );

        table = new JTable(model);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addBilling());
        paid.addActionListener(e -> markAsPaid());
        receipt.addActionListener(e -> printReceipt());
        clear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedBilling();
        });

        loadBillings();
    }

    private void loadBillings() {
        model.setRowCount(0);

        String sql = "SELECT *, total_nights * room_rate AS total_amount FROM billing_records";

        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("billing_id"),
                    rs.getString("reservation_id"),
                    rs.getString("guest_name"),
                    rs.getString("room_number"),
                    rs.getInt("total_nights"),
                    rs.getDouble("room_rate"),
                    rs.getDouble("total_amount"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status")
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void addBilling() {
        try {
            String billingID = txtBillingID.getText().trim();
            String reservationID = txtReservationID.getText().trim();
            String guestName = txtGuestName.getText().trim();
            String room = txtRoom.getText().trim();
            int nights = Integer.parseInt(txtNights.getText().trim());
            double rate = Double.parseDouble(txtRate.getText().trim());

            if (billingID.isEmpty() || reservationID.isEmpty()
                    || guestName.isEmpty() || room.isEmpty()
                    || nights <= 0 || rate <= 0) {
                showError("Please enter valid billing information.");
                return;
            }

            String sql = "INSERT INTO billing_records " +
                "(billing_id, reservation_id, guest_name, room_number, " +
                "total_nights, room_rate, payment_method, payment_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'UNPAID')";

            try (Connection con = TestConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, billingID);
                ps.setString(2, reservationID);
                ps.setString(3, guestName);
                ps.setString(4, room);
                ps.setInt(5, nights);
                ps.setDouble(6, rate);
                ps.setString(7, cmbPayment.getSelectedItem().toString());

                ps.executeUpdate();
            }

            loadBillings();
            clearFields();
            JOptionPane.showMessageDialog(this, "Billing added successfully.");

        } catch (NumberFormatException e) {
            showError("Enter valid numbers for nights and rate.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void markAsPaid() {
        int row = table.getSelectedRow();

        if (row < 0) {
            showError("Select a billing record first.");
            return;
        }

        String id = model.getValueAt(row, 0).toString();

        try (Connection con = TestConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE billing_records SET payment_status='PAID' WHERE billing_id=?"
             )) {

            ps.setString(1, id);
            ps.executeUpdate();

            loadBillings();
            JOptionPane.showMessageDialog(this, "Billing marked as PAID.");

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void printReceipt() {
        int row = table.getSelectedRow();

        if (row < 0) {
            showError("Select a billing record first.");
            return;
        }

        String receipt = """
                ========== HOTEL RECEIPT ==========
                Billing ID: %s
                Reservation ID: %s
                Guest: %s
                Room: %s
                Nights: %s
                Rate: %s
                Total: %s
                Payment: %s
                Status: %s
                ===================================""".formatted(
                model.getValueAt(row, 0),
                model.getValueAt(row, 1),
                model.getValueAt(row, 2),
                model.getValueAt(row, 3),
                model.getValueAt(row, 4),
                model.getValueAt(row, 5),
                model.getValueAt(row, 6),
                model.getValueAt(row, 7),
                model.getValueAt(row, 8)
        );

        JTextArea area = new JTextArea(receipt);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadSelectedBilling() {
        int row = table.getSelectedRow();

        if (row >= 0) {
            txtBillingID.setText(model.getValueAt(row, 0).toString());
            txtReservationID.setText(model.getValueAt(row, 1).toString());
            txtGuestName.setText(model.getValueAt(row, 2).toString());
            txtRoom.setText(model.getValueAt(row, 3).toString());
            txtNights.setText(model.getValueAt(row, 4).toString());
            txtRate.setText(model.getValueAt(row, 5).toString());
            cmbPayment.setSelectedItem(model.getValueAt(row, 7).toString());
        }
    }

    private void clearFields() {
        txtBillingID.setText("");
        txtReservationID.setText("");
        txtGuestName.setText("");
        txtRoom.setText("");
        txtNights.setText("");
        txtRate.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BillingRecordsGUI().setVisible(true));
    }
}