import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class GuestGUI extends JFrame {

    private final JTextField txtGuestID, txtName, txtContact, txtEmail, txtAddress;
    private final JTable table;
    private final DefaultTableModel model;

    public GuestGUI() {
        setTitle("Guest Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));

        txtGuestID = new JTextField();
        txtName = new JTextField();
        txtContact = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();

        form.add(new JLabel("Guest ID:"));
        form.add(txtGuestID);
        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Contact:"));
        form.add(txtContact);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);
        form.add(new JLabel("Address:"));
        form.add(txtAddress);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");

        JPanel buttons = new JPanel();
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        model = new DefaultTableModel(
            new String[]{"Guest ID", "Name", "Contact", "Email", "Address"}, 0
        );

        table = new JTable(model);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addGuest());
        update.addActionListener(e -> updateGuest());
        delete.addActionListener(e -> deleteGuest());
        clear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedGuest();
        });

        loadGuests();
    }

    private void loadGuests() {
        model.setRowCount(0);

        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM guests")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("guest_id"),
                    rs.getString("name"),
                    rs.getString("contact"),
                    rs.getString("email"),
                    rs.getString("address")
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void addGuest() {
        try {
            int id = Integer.parseInt(txtGuestID.getText().trim());
            String name = txtName.getText().trim();

            if (name.isEmpty()) {
                showError("Enter guest name.");
                return;
            }

            String sql = "INSERT INTO guests (guest_id, name, contact, email, address) VALUES (?, ?, ?, ?, ?)";

            try (Connection con = TestConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);
                ps.setString(2, name);
                ps.setString(3, txtContact.getText().trim());
                ps.setString(4, txtEmail.getText().trim());
                ps.setString(5, txtAddress.getText().trim());

                ps.executeUpdate();
            }

            loadGuests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Guest added successfully.");

        } catch (NumberFormatException e) {
            showError("Guest ID must be a number.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void updateGuest() {
        try {
            int id = Integer.parseInt(txtGuestID.getText().trim());

            String sql = "UPDATE guests SET name=?, contact=?, email=?, address=? WHERE guest_id=?";

            try (Connection con = TestConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, txtName.getText().trim());
                ps.setString(2, txtContact.getText().trim());
                ps.setString(3, txtEmail.getText().trim());
                ps.setString(4, txtAddress.getText().trim());
                ps.setInt(5, id);

                if (ps.executeUpdate() == 0) {
                    showError("Guest not found.");
                    return;
                }
            }

            loadGuests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Guest updated successfully.");

        } catch (NumberFormatException e) {
            showError("Select a valid guest.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void deleteGuest() {
        try {
            int id = Integer.parseInt(txtGuestID.getText().trim());

            int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this guest?", "Confirm", JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            try (Connection con = TestConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM guests WHERE guest_id=?"
                 )) {

                ps.setInt(1, id);
                ps.executeUpdate();
            }

            loadGuests();
            clearFields();
            JOptionPane.showMessageDialog(this, "Guest deleted successfully.");

        } catch (NumberFormatException e) {
            showError("Select a guest first.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void loadSelectedGuest() {
        int row = table.getSelectedRow();

        if (row >= 0) {
            txtGuestID.setText(model.getValueAt(row, 0).toString());
            txtName.setText(model.getValueAt(row, 1).toString());
            txtContact.setText(model.getValueAt(row, 2).toString());
            txtEmail.setText(model.getValueAt(row, 3).toString());
            txtAddress.setText(model.getValueAt(row, 4).toString());
        }
    }

    private void clearFields() {
        txtGuestID.setText("");
        txtName.setText("");
        txtContact.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuestGUI().setVisible(true));
    }
}