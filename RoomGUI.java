import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class RoomGUI extends JFrame {

    private JTextField roomNumberField;
    private JComboBox<String> categoryCombo;
    private JTextField priceField;
    private JComboBox<String> statusCombo;

    private JTable roomTable;
    private DefaultTableModel tableModel;

    public RoomGUI() {
        setTitle("Room Management System");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("ROOM MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Room Information"));

        roomNumberField = new JTextField();
        categoryCombo = new JComboBox<>(new String[]{
            "Single", "Double", "Deluxe", "Suite"
        });
        priceField = new JTextField();
        statusCombo = new JComboBox<>(new String[]{
            "Available", "Occupied", "Reserved", "Maintenance"
        });

        inputPanel.add(new JLabel("Room Number:"));
        inputPanel.add(roomNumberField);

        inputPanel.add(new JLabel("Room Category:"));
        inputPanel.add(categoryCombo);

        inputPanel.add(new JLabel("Room Price (PHP):"));
        inputPanel.add(priceField);

        inputPanel.add(new JLabel("Room Status:"));
        inputPanel.add(statusCombo);

        tableModel = new DefaultTableModel(
            new String[]{"Room Number", "Category", "Price", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Room Records"));

        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("Add Room");
        JButton updateButton = new JButton("Update Room");
        JButton deleteButton = new JButton("Delete Room");
        JButton clearButton = new JButton("Clear Fields");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        addButton.addActionListener(e -> addRoom());
        updateButton.addActionListener(e -> updateRoom());
        deleteButton.addActionListener(e -> deleteRoom());
        clearButton.addActionListener(e -> clearFields());

        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = roomTable.getSelectedRow();
                if (row >= 0) {
                    roomNumberField.setText(tableModel.getValueAt(row, 0).toString());
                    categoryCombo.setSelectedItem(tableModel.getValueAt(row, 1).toString());
                    priceField.setText(tableModel.getValueAt(row, 2).toString());
                    statusCombo.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                }
            }
        });
    }

    private void addRoom() {
        try {
            String roomNumber = roomNumberField.getText().trim();
            String category = categoryCombo.getSelectedItem().toString();
            String status = statusCombo.getSelectedItem().toString();

            if (roomNumber.isEmpty() || priceField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all fields!");
                return;
            }

            double price = Double.parseDouble(priceField.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Price cannot be negative!");
                return;
            }

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (tableModel.getValueAt(i, 0).toString().equalsIgnoreCase(roomNumber)) {
                    JOptionPane.showMessageDialog(this, "Room number already exists!");
                    return;
                }
            }

            Room room = new Room(roomNumber, category, price, status);
            tableModel.addRow(new Object[]{
                room.getRoomNumber(),
                room.getCategory(),
                String.format("%.2f", room.getPrice()),
                room.getStatus()
            });

            JOptionPane.showMessageDialog(this, "Room added successfully!");
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid room price!");
        }
    }

    private void updateRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a room to update!");
            return;
        }

        try {
            String roomNumber = roomNumberField.getText().trim();
            if (roomNumber.isEmpty() || priceField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all fields!");
                return;
            }

            double price = Double.parseDouble(priceField.getText().trim());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Price cannot be negative!");
                return;
            }

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                if (i != row && tableModel.getValueAt(i, 0).toString().equalsIgnoreCase(roomNumber)) {
                    JOptionPane.showMessageDialog(this, "Room number already exists!");
                    return;
                }
            }

            tableModel.setValueAt(roomNumber, row, 0);
            tableModel.setValueAt(categoryCombo.getSelectedItem(), row, 1);
            tableModel.setValueAt(String.format("%.2f", price), row, 2);
            tableModel.setValueAt(statusCombo.getSelectedItem(), row, 3);

            JOptionPane.showMessageDialog(this, "Room updated successfully!");
            clearFields();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid room price!");
        }
    }

    private void deleteRoom() {
        int row = roomTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a room to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this room?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeRow(row);
            JOptionPane.showMessageDialog(this, "Room deleted successfully!");
            clearFields();
        }
    }

    private void clearFields() {
        roomNumberField.setText("");
        categoryCombo.setSelectedIndex(0);
        priceField.setText("");
        statusCombo.setSelectedIndex(0);
        roomTable.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RoomGUI().setVisible(true));
    }
}
