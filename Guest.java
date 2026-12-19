<<<<<<< HEAD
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
=======
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class Guest {
    private final String guestId;
    private String fullName;
    private String contactNumber;
    private String email;
    private String address;

    public Guest(String guestId, String fullName, String contactNumber, String email, String address) {
        this.guestId = guestId;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
>>>>>>> aff4894 (jerichosql)
        this.email = email;
        this.address = address;
    }

<<<<<<< HEAD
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
=======
    public String getGuestId() {
        return guestId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public boolean isValidEmail() {
        return email != null && email.contains("@") && email.contains(".");
    }

    public boolean isValidContact() {
        return contactNumber != null && contactNumber.length() >= 11;
    }

    public String getInfo() {
        return "Guest ID: " + guestId + "\n"
             + "Name: " + fullName + "\n"
             + "Contact: " + contactNumber + "\n"
             + "Email: " + email + "\n"
             + "Address: " + address + "\n"
             + "--------------------------\n";
    }

    @Override
    public String toString() {
        return "ID: " + guestId + " | Name: " + fullName + " | Contact: " + contactNumber +
               " | Email: " + email + " | Address: " + address;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Hotel Guest Management");
            frame.setSize(850, 650);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            ArrayList<Guest> guestList = new ArrayList<>();

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 20));
            topPanel.setBackground(new Color(30, 47, 92));
            topPanel.setPreferredSize(new Dimension(850, 85));
            JLabel title = new JLabel("GUEST INFORMATION");
            title.setFont(new Font("Arial", Font.BOLD, 32));
            title.setForeground(Color.WHITE);
            topPanel.add(title);
            frame.add(topPanel, BorderLayout.NORTH);

            JPanel center = new JPanel(new BorderLayout());
            center.setBackground(Color.WHITE);
            center.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(Color.WHITE);
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(10, 10, 10, 10);
            c.fill = GridBagConstraints.HORIZONTAL;

            Font labelFont = new Font("Arial", Font.BOLD, 16);
            Font fieldFont = new Font("Arial", Font.PLAIN, 15);

            JLabel lblId = new JLabel("Guest ID:");
            lblId.setFont(labelFont);
            JTextField txtId = new JTextField();
            txtId.setFont(fieldFont);

            JLabel lblName = new JLabel("Name:");
            lblName.setFont(labelFont);
            JTextField txtName = new JTextField();
            txtName.setFont(fieldFont);

            JLabel lblContact = new JLabel("Contact:");
            lblContact.setFont(labelFont);
            JTextField txtContact = new JTextField();
            txtContact.setFont(fieldFont);

            JLabel lblEmail = new JLabel("Email:");
            lblEmail.setFont(labelFont);
            JTextField txtEmail = new JTextField();
            txtEmail.setFont(fieldFont);

            JLabel lblAddress = new JLabel("Address:");
            lblAddress.setFont(labelFont);
            JTextField txtAddress = new JTextField();
            txtAddress.setFont(fieldFont);

            c.gridx = 0; c.gridy = 0; c.weightx = 0;
            form.add(lblId, c);
            c.gridx = 1; c.weightx = 1;
            form.add(txtId, c);
            c.gridx = 2; c.weightx = 0;
            form.add(lblName, c);
            c.gridx = 3; c.weightx = 1;
            form.add(txtName, c);

            c.gridx = 0; c.gridy = 1; c.weightx = 0;
            form.add(lblContact, c);
            c.gridx = 1; c.weightx = 1;
            form.add(txtContact, c);
            c.gridx = 2; c.weightx = 0;
            form.add(lblEmail, c);
            c.gridx = 3; c.weightx = 1;
            form.add(txtEmail, c);

            c.gridx = 0; c.gridy = 2; c.weightx = 0;
            form.add(lblAddress, c);
            c.gridx = 1; c.gridy = 2; c.gridwidth = 3; c.weightx = 1;
            form.add(txtAddress, c);
            c.gridwidth = 1;

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            btnPanel.setBackground(Color.WHITE);

            JButton btnAdd = new JButton("Add Guest");
            btnAdd.setBackground(new Color(30, 47, 92));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setFont(new Font("Arial", Font.BOLD, 16));
            btnAdd.setPreferredSize(new Dimension(150, 42));

            JButton btnClear = new JButton("Clear");
            btnClear.setBackground(new Color(200, 40, 40));
            btnClear.setForeground(Color.WHITE);
            btnClear.setFont(new Font("Arial", Font.BOLD, 16));
            btnClear.setPreferredSize(new Dimension(130, 42));

            btnPanel.add(btnAdd);
            btnPanel.add(btnClear);

            JTextArea displayArea = new JTextArea();
            displayArea.setEditable(false);
            displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            displayArea.setText("Guest Information Display:\n--- Current Guests ---\n[No guests added yet.]\n\nStatus: Ready | Total Guests: 0");
            displayArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JScrollPane scroll = new JScrollPane(displayArea);
            scroll.setPreferredSize(new Dimension(750, 150));

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setBackground(Color.WHITE);
            bottom.add(btnPanel, BorderLayout.NORTH);
            bottom.add(scroll, BorderLayout.CENTER);

            center.add(form, BorderLayout.NORTH);
            center.add(bottom, BorderLayout.CENTER);
            frame.add(center, BorderLayout.CENTER);

            Runnable clearForm = () -> {
                txtId.setText("");
                txtName.setText("");
                txtContact.setText("");
                txtEmail.setText("");
                txtAddress.setText("");
            };

            btnAdd.addActionListener(e -> {
                String id = txtId.getText().trim();
                String name = txtName.getText().trim();
                String contact = txtContact.getText().trim();
                String email = txtEmail.getText().trim();
                String address = txtAddress.getText().trim();

                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter Guest ID!");
                    return;
                }
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter name!");
                    return;
                }
                if (name.matches(".*\\d.*")) {
                    JOptionPane.showMessageDialog(frame, "Invalid! Name should not contain numbers!");
                    return;
                }
                for (Guest existing : guestList) {
                    if (existing.getGuestId().equalsIgnoreCase(id)) {
                        JOptionPane.showMessageDialog(frame, "Guest ID already exists!");
                        return;
                    }
                }

                Guest g = new Guest(id, name, contact, email, address);
                if (!g.isValidContact()) {
                    JOptionPane.showMessageDialog(frame, "Contact number must be at least 11 characters!");
                    return;
                }
                if (!email.isEmpty() && !g.isValidEmail()) {
                    JOptionPane.showMessageDialog(frame, "Invalid email address!");
                    return;
                }

                guestList.add(g);

                StringBuilder all = new StringBuilder("Guest Information Display:\n--- Current Guests ---\n");
                for (Guest guest : guestList) {
                    all.append(guest.getInfo());
                }
                all.append("\nStatus: Ready | Total Guests: ").append(guestList.size());
                displayArea.setText(all.toString());

                JOptionPane.showMessageDialog(frame, "Guest Added Successfully!");
                clearForm.run();
            });

            btnClear.addActionListener(e -> clearForm.run());

            frame.setVisible(true);
        });
>>>>>>> aff4894 (jerichosql)
    }
}