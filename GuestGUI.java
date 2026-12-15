import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class GuestGUI extends JFrame {
    private JTextField txtGuestId, txtName, txtContact, txtEmail, txtAddress;
    private JTable table;
    private DefaultTableModel model;
    private ArrayList<Guest> guestList = new ArrayList<>();
    private int counter = 1;

    public GuestGUI() {
        setTitle("Guest Management - Hotel System");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(25, 25, 112));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("GUEST INFORMATION");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // ===== TOP PANEL - FORM + BUTTONS =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 240, 240));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 15, 15));
        formPanel.setBackground(new Color(240, 240, 240));

        txtGuestId = new JTextField("G001");
        txtGuestId.setEditable(false);
        txtName = new JTextField();
        txtContact = new JTextField();
        txtEmail = new JTextField();
        txtAddress = new JTextField();

        Font labelFont = new Font("Arial", Font.BOLD, 14);
        JLabel l1 = new JLabel("Guest ID:"); l1.setFont(labelFont);
        JLabel l2 = new JLabel("Name:"); l2.setFont(labelFont);
        JLabel l3 = new JLabel("Contact:"); l3.setFont(labelFont);
        JLabel l4 = new JLabel("Email:"); l4.setFont(labelFont);
        JLabel l5 = new JLabel("Address:"); l5.setFont(labelFont);

        formPanel.add(l1); formPanel.add(txtGuestId);
        formPanel.add(l2); formPanel.add(txtName);
        formPanel.add(l3); formPanel.add(txtContact);
        formPanel.add(l4); formPanel.add(txtEmail);
        formPanel.add(l5); formPanel.add(txtAddress);
        formPanel.add(new JLabel("")); formPanel.add(new JLabel(""));

        // ===== BUTTONS =====
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setBackground(new Color(240, 240, 240));

        JButton btnAdd = new JButton("Add Guest");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.setBackground(new Color(34, 139, 34));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Arial", Font.BOLD, 14));
        btnAdd.setPreferredSize(new Dimension(140, 40));

        btnUpdate.setBackground(new Color(30, 144, 255));
        btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setFont(new Font("Arial", Font.BOLD, 14));
        btnUpdate.setPreferredSize(new Dimension(140, 40));

        btnDelete.setBackground(Color.RED);
        btnDelete.setForeground(Color.WHITE);
        btnDelete.setFont(new Font("Arial", Font.BOLD, 14));
        btnDelete.setPreferredSize(new Dimension(140, 40));

        btnClear.setBackground(Color.GRAY);
        btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 14));
        btnClear.setPreferredSize(new Dimension(140, 40));

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(btnPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // ===== TABLE =====
        String[] columns = {"ID", "Name", "Contact", "Email", "Address"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Guest Information Display"));
        add(scroll, BorderLayout.CENTER);

        // ===== ADD - MO-HIMO UG BAG-O NGA ID =====
        btnAdd.addActionListener(e -> {
            if (txtName.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Name!");
                return;
            }
            String id = "G" + String.format("%03d", counter++);
            Guest g = new Guest(id, txtName.getText().trim(), txtContact.getText().trim(), txtEmail.getText().trim(), txtAddress.getText().trim());
            guestList.add(g);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Guest Added! ID: " + id);
            clearFields();
        });

        // ===== UPDATE - DILI MO-HIMO UG BAG-O NGA ID! MAGPABILIN ANG DAAN! =====
        btnUpdate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka guest sa table!");
                return;
            }
            // KUHAON ANG DAAN NGA ID
            String oldId = guestList.get(row).getGuestId();

            Guest g = guestList.get(row);
            g.setName(txtName.getText().trim());
            g.setContact(txtContact.getText().trim());
            g.setEmail(txtEmail.getText().trim());
            g.setAddress(txtAddress.getText().trim());
            refreshTable();
            // IBALIK ANG DAAN NGA ID SA TEXTFIELD
            txtGuestId.setText(oldId);
            JOptionPane.showMessageDialog(this, "Guest Updated! ID nagpabilin: " + oldId);
        });

        // ===== DELETE =====
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka guest sa table!");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Sure ka i-delete?", "Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                guestList.remove(row);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Guest Deleted!");
                clearFields();
            }
        });

        btnClear.addActionListener(e -> clearFields());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                Guest g = guestList.get(row);
                txtGuestId.setText(g.getGuestId());
                txtName.setText(g.getName());
                txtContact.setText(g.getContact());
                txtEmail.setText(g.getEmail());
                txtAddress.setText(g.getAddress());
            }
        });
    }

    private void clearFields() {
        txtGuestId.setText("G" + String.format("%03d", counter));
        txtName.setText("");
        txtContact.setText("");
        txtEmail.setText("");
        txtAddress.setText("");
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Guest g : guestList) {
            model.addRow(new Object[]{g.getGuestId(), g.getName(), g.getContact(), g.getEmail(), g.getAddress()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuestGUI().setVisible(true));
    }
}

class Guest {
    private String guestId;
    private String name;
    private String contact;
    private String email;
    private String address;

    public Guest(String guestId, String name, String contact, String email, String address) {
        this.guestId = guestId;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.address = address;
    }

    public String getGuestId() { return guestId; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public void setName(String name) { this.name = name; }
    public void setContact(String contact) { this.contact = contact; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
}