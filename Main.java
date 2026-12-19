import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Main extends JFrame {

    private final JLabel lblDbStatus = new JLabel("DB: Checking...");
    private final JLabel lblAvailRooms = new JLabel("0");
    private final JLabel lblOccupiedRooms = new JLabel("0");
    private final JLabel lblActiveRes = new JLabel("0");
    private final JLabel lblBillingSum = new JLabel("PHP 0.00");

    private DefaultTableModel guestModel;
    private DefaultTableModel roomModel;
    private DefaultTableModel resModel;
    private DefaultTableModel billingModel;
    private CheckInOutPanel checkInOutPanel;

    public Main() {
        setTitle("Hotel Management System - Dashboard");
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buildHeaderAndKpis(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Guests", buildGuestsTab());
        tabs.addTab("Rooms", buildRoomsTab());
        tabs.addTab("Reservations", buildReservationsTab());

        checkInOutPanel = new CheckInOutPanel(this::refreshAll);
        tabs.addTab("Check-In / Out", checkInOutPanel);

        tabs.addTab("Billing & Receipt", buildBillingTab());

        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildHeaderAndKpis() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 47, 92));
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel title = new JLabel("HOTEL MANAGEMENT DASHBOARD");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        lblDbStatus.setForeground(new Color(180, 255, 195));
        lblDbStatus.setFont(new Font("Arial", Font.BOLD, 13));

        topBar.add(title, BorderLayout.WEST);
        topBar.add(lblDbStatus, BorderLayout.EAST);

        JPanel kpis = new JPanel(new GridLayout(1, 4, 10, 10));
        kpis.add(kpiCard("Available Rooms", lblAvailRooms));
        kpis.add(kpiCard("Occupied Rooms", lblOccupiedRooms));
        kpis.add(kpiCard("Active Reservations", lblActiveRes));
        kpis.add(kpiCard("Total Billing", lblBillingSum));

        wrapper.add(topBar, BorderLayout.NORTH);
        wrapper.add(kpis, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel kpiCard(String label, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 216, 225)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        card.setBackground(Color.WHITE);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        valueLabel.setFont(new Font("Arial", Font.BOLD, 20));

        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildGuestsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtId = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtContact = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAddress = new JTextField();

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Guest ID:")); form.add(txtId);
        form.add(new JLabel("Full Name:")); form.add(txtName);
        form.add(new JLabel("Contact (11+):")); form.add(txtContact);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Address:")); form.add(txtAddress);

        JButton btnSave = new JButton("Save Guest to MySQL");
        form.add(new JLabel(""));
        form.add(btnSave);

        guestModel = new DefaultTableModel(
            new String[]{"Guest ID", "Name", "Contact", "Email", "Address"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        btnSave.addActionListener(e -> {
            Guest g = new Guest(
                txtId.getText().trim(),
                txtName.getText().trim(),
                txtContact.getText().trim(),
                txtEmail.getText().trim(),
                txtAddress.getText().trim()
            );

            if (g.getGuestId().isEmpty() || g.getFullName().isEmpty() || !g.isValidContact() || !g.isValidEmail()) {
                JOptionPane.showMessageDialog(this, "I-check ang Guest ID, Name, Contact (>=11 digits), at Email.");
                return;
            }

            String sql = "INSERT INTO guests (guest_id, full_name, contact_number, email, address) VALUES (?, ?, ?, ?, ?)";
            try (Connection con = TestConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, g.getGuestId());
                ps.setString(2, g.getFullName());
                ps.setString(3, g.getContactNumber());
                ps.setString(4, g.getEmail());
                ps.setString(5, g.getAddress());
                ps.executeUpdate();

                txtId.setText("");
                txtName.setText("");
                txtContact.setText("");
                txtEmail.setText("");
                txtAddress.setText("");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Na-save ang guest sa MySQL!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(guestModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRoomsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtRoom = new JTextField();
        JTextField txtCategory = new JTextField();
        JTextField txtPrice = new JTextField();
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"AVAILABLE", "OCCUPIED", "MAINTENANCE"});

        JPanel form = new JPanel(new GridLayout(2, 5, 8, 8));
        form.add(new JLabel("Room No:"));
        form.add(new JLabel("Category:"));
        form.add(new JLabel("Price:"));
        form.add(new JLabel("Status:"));
        form.add(new JLabel(""));

        form.add(txtRoom);
        form.add(txtCategory);
        form.add(txtPrice);
        form.add(cmbStatus);

        JButton btnSave = new JButton("Save / Update Room");
        form.add(btnSave);

        roomModel = new DefaultTableModel(
            new String[]{"Room No", "Category", "Price", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        btnSave.addActionListener(e -> {
            try {
                Room r = new Room(
                    txtRoom.getText().trim(),
                    txtCategory.getText().trim(),
                    Double.parseDouble(txtPrice.getText().trim()),
                    cmbStatus.getSelectedItem().toString()
                );

                String sql = """
                    INSERT INTO rooms (room_number, category, price, status)
                    VALUES (?, ?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        category = VALUES(category),
                        price = VALUES(price),
                        status = VALUES(status)
                    """;

                try (Connection con = TestConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, r.getRoomNumber());
                    ps.setString(2, r.getCategory());
                    ps.setDouble(3, r.getPrice());
                    ps.setString(4, r.getStatus());
                    ps.executeUpdate();

                    txtRoom.setText("");
                    txtCategory.setText("");
                    txtPrice.setText("");
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Na-save ang room sa MySQL!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(roomModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReservationsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtResId = new JTextField();
        JTextField txtGuestId = new JTextField();
        JTextField txtGuestName = new JTextField();
        JTextField txtRoomNo = new JTextField();
        JTextField txtIn = new JTextField(LocalDate.now().toString());
        JTextField txtOut = new JTextField(LocalDate.now().plusDays(1).toString());

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Reservation ID:")); form.add(txtResId);
        form.add(new JLabel("Guest ID:")); form.add(txtGuestId);
        form.add(new JLabel("Guest Name:")); form.add(txtGuestName);
        form.add(new JLabel("Room No:")); form.add(txtRoomNo);
        form.add(new JLabel("Check-In (YYYY-MM-DD):")); form.add(txtIn);
        form.add(new JLabel("Check-Out (YYYY-MM-DD):")); form.add(txtOut);

        resModel = new DefaultTableModel(
            new String[]{"Res ID", "Guest ID", "Guest Name", "Room", "Check-In", "Check-Out", "Nights", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JButton btnBook = new JButton("Create Reservation");
        btnBook.addActionListener(e -> {
            try {
                Reservation res = new Reservation(
                    txtResId.getText().trim(),
                    txtGuestId.getText().trim(),
                    txtGuestName.getText().trim(),
                    txtRoomNo.getText().trim(),
                    LocalDate.parse(txtIn.getText().trim()),
                    LocalDate.parse(txtOut.getText().trim()),
                    "BOOKED"
                );

                String sql = """
                    INSERT INTO reservations
                    (reservation_id, guest_id, guest_name, room_number, check_in_date, check_out_date, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

                try (Connection con = TestConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, res.getReservationId());
                    ps.setString(2, res.getGuestId());
                    ps.setString(3, res.getGuestName());
                    ps.setString(4, res.getRoomNumber());
                    ps.setDate(5, Date.valueOf(res.getCheckInDate()));
                    ps.setDate(6, Date.valueOf(res.getCheckOutDate()));
                    ps.setString(7, res.getStatus());
                    ps.executeUpdate();

                    txtResId.setText("");
                    txtGuestId.setText("");
                    txtGuestName.setText("");
                    txtRoomNo.setText("");
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Na-save ang reservation sa MySQL!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(btnBook, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(resModel)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBillingTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField txtBillId = new JTextField();
        JTextField txtResId = new JTextField();
        JTextField txtGuest = new JTextField();
        JTextField txtRoom = new JTextField();
        JTextField txtNights = new JTextField("1");
        JTextField txtRate = new JTextField("1000");
        JComboBox<String> cmbMethod = new JComboBox<>(new String[]{"CASH", "GCASH", "CARD"});
        JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"UNPAID", "PAID"});

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.add(new JLabel("Billing ID:")); form.add(txtBillId);
        form.add(new JLabel("Reservation ID:")); form.add(txtResId);
        form.add(new JLabel("Guest Name:")); form.add(txtGuest);
        form.add(new JLabel("Room No:")); form.add(txtRoom);
        form.add(new JLabel("Nights:")); form.add(txtNights);
        form.add(new JLabel("Rate:")); form.add(txtRate);
        form.add(new JLabel("Method:")); form.add(cmbMethod);
        form.add(new JLabel("Status:")); form.add(cmbStatus);

        JTextArea receiptArea = new JTextArea(10, 32);
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        billingModel = new DefaultTableModel(
            new String[]{"Billing ID", "Res ID", "Guest", "Room", "Nights", "Rate", "Total", "Method", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JButton btnSave = new JButton("Save Billing & Show Receipt");
        btnSave.addActionListener(e -> {
            try {
                BillingRecords b = new BillingRecords(
                    txtBillId.getText().trim(),
                    txtResId.getText().trim(),
                    txtGuest.getText().trim(),
                    txtRoom.getText().trim(),
                    Integer.parseInt(txtNights.getText().trim()),
                    Double.parseDouble(txtRate.getText().trim()),
                    cmbMethod.getSelectedItem().toString(),
                    cmbStatus.getSelectedItem().toString()
                );

                String sql = """
                    INSERT INTO billing_records
                    (billing_id, reservation_id, guest_name, room_number, total_nights, room_rate, total_amount, payment_method, payment_status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

                try (Connection con = TestConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, b.getBillingId());
                    ps.setString(2, b.getReservationId());
                    ps.setString(3, b.getGuestName());
                    ps.setString(4, b.getRoomNumber());
                    ps.setInt(5, b.getTotalNights());
                    ps.setDouble(6, b.getRoomRate());
                    ps.setDouble(7, b.getTotalAmount());
                    ps.setString(8, b.getPaymentMethod());
                    ps.setString(9, b.getPaymentStatus());
                    ps.executeUpdate();
                }

                receiptArea.setText(b.getReceipt());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Na-save ang billing sa MySQL!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(btnSave, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            new JScrollPane(new JTable(billingModel)),
            new JScrollPane(receiptArea)
        );
        split.setResizeWeight(0.68);

        panel.add(top, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    public void refreshAll() {
        if (!TestConnection.isConnected()) {
            lblDbStatus.setText("DB: Disconnected");
            lblDbStatus.setForeground(new Color(255, 160, 160));
            return;
        }
        lblDbStatus.setText("DB: Connected (hotels_db)");
        lblDbStatus.setForeground(new Color(180, 255, 195));

        loadGuests();
        loadRooms();
        loadReservations();
        loadBilling();
        if (checkInOutPanel != null) {
            checkInOutPanel.loadRecords();
        }
    }

    private void loadGuests() {
        guestModel.setRowCount(0);
        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM guests")) {
            while (rs.next()) {
                guestModel.addRow(new Object[]{
                    rs.getString("guest_id"),
                    rs.getString("full_name"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("address")
                });
            }
        } catch (SQLException ignored) {}
    }

    private void loadRooms() {
        roomModel.setRowCount(0);
        int avail = 0;
        int occ = 0;
        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM rooms ORDER BY room_number")) {
            while (rs.next()) {
                String status = rs.getString("status");
                if ("AVAILABLE".equalsIgnoreCase(status)) avail++;
                if ("OCCUPIED".equalsIgnoreCase(status)) occ++;
                roomModel.addRow(new Object[]{
                    rs.getString("room_number"),
                    rs.getString("category"),
                    rs.getDouble("price"),
                    status
                });
            }
        } catch (SQLException ignored) {}
        lblAvailRooms.setText(String.valueOf(avail));
        lblOccupiedRooms.setText(String.valueOf(occ));
    }

    private void loadReservations() {
        resModel.setRowCount(0);
        int active = 0;
        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM reservations ORDER BY check_in_date DESC")) {
            while (rs.next()) {
                LocalDate in = rs.getDate("check_in_date").toLocalDate();
                LocalDate out = rs.getDate("check_out_date").toLocalDate();
                String status = rs.getString("status");
                if ("BOOKED".equalsIgnoreCase(status) || "CHECKED-IN".equalsIgnoreCase(status)) active++;
                Reservation r = new Reservation(
                    rs.getString("reservation_id"),
                    rs.getString("guest_id"),
                    rs.getString("guest_name"),
                    rs.getString("room_number"),
                    in,
                    out,
                    status
                );
                resModel.addRow(new Object[]{
                    r.getReservationId(), r.getGuestId(), r.getGuestName(), r.getRoomNumber(),
                    in, out, r.getTotalNights(), status
                });
            }
        } catch (SQLException ignored) {}
        lblActiveRes.setText(String.valueOf(active));
    }

    private void loadBilling() {
        billingModel.setRowCount(0);
        double total = 0;
        try (Connection con = TestConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM billing_records ORDER BY billing_id DESC")) {
            while (rs.next()) {
                double amt = rs.getDouble("total_amount");
                total += amt;
                billingModel.addRow(new Object[]{
                    rs.getString("billing_id"),
                    rs.getString("reservation_id"),
                    rs.getString("guest_name"),
                    rs.getString("room_number"),
                    rs.getInt("total_nights"),
                    rs.getDouble("room_rate"),
                    amt,
                    rs.getString("payment_method"),
                    rs.getString("payment_status")
                });
            }
        } catch (SQLException ignored) {}
        lblBillingSum.setText(String.format("PHP %.2f", total));
    }

    // --- Check-In / Out Panel ---
    static class CheckInOutPanel extends JPanel {
        private final JTextField txtId, txtReservationID, txtGuestName, txtRoomNumber;
        private final JComboBox<String> cmbStatus;
        private final JTable table;
        private final DefaultTableModel model;
        private final Runnable onDataChanged;

        CheckInOutPanel(Runnable onDataChanged) {
            this.onDataChanged = onDataChanged;
            setLayout(new BorderLayout(10, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
            txtId = new JTextField();
            txtReservationID = new JTextField();
            txtGuestName = new JTextField();
            txtRoomNumber = new JTextField();
            cmbStatus = new JComboBox<>(new String[]{"CHECKED-IN", "CHECKED-OUT"});

            form.add(new JLabel("Record ID:")); form.add(txtId);
            form.add(new JLabel("Reservation ID:")); form.add(txtReservationID);
            form.add(new JLabel("Guest Name:")); form.add(txtGuestName);
            form.add(new JLabel("Room Number:")); form.add(txtRoomNumber);
            form.add(new JLabel("Status:")); form.add(cmbStatus);

            JButton btnCheckIn = new JButton("Check In");
            JButton btnCheckOut = new JButton("Check Out");
            JButton btnClear = new JButton("Clear");

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttons.add(btnCheckIn);
            buttons.add(btnCheckOut);
            buttons.add(btnClear);

            model = new DefaultTableModel(
                new String[]{"ID", "Reservation ID", "Guest Name", "Room", "Check-In Time", "Check-Out Time", "Status"}, 0
            ) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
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

        void loadRecords() {
            model.setRowCount(0);
            try (Connection con = TestConnection.getConnection();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM check_in_out ORDER BY check_in_time DESC")) {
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
                showError("Kumpletuhin ang lahat ng fields.");
                return;
            }

            String insertSql = "INSERT INTO check_in_out (id, reservation_id, guest_name, room_number, check_in_time, check_out_time, status) VALUES (?, ?, ?, ?, ?, NULL, 'CHECKED-IN')";
            String updateRoomSql = "UPDATE rooms SET status='OCCUPIED' WHERE room_number=?";
            String updateResSql = "UPDATE reservations SET status='CHECKED-IN' WHERE reservation_id=?";

            try (Connection con = TestConnection.getConnection()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(insertSql);
                     PreparedStatement psRoom = con.prepareStatement(updateRoomSql);
                     PreparedStatement psRes = con.prepareStatement(updateResSql)) {
                    ps.setString(1, id);
                    ps.setString(2, resId);
                    ps.setString(3, guest);
                    ps.setString(4, room);
                    ps.setString(5, nowTimestamp());
                    ps.executeUpdate();

                    psRoom.setString(1, room);
                    psRoom.executeUpdate();

                    psRes.setString(1, resId);
                    psRes.executeUpdate();

                    con.commit();
                    loadRecords();
                    clearFields();
                    if (onDataChanged != null) onDataChanged.run();
                    JOptionPane.showMessageDialog(this, "Na-check in sa MySQL!");
                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
            } catch (SQLException e) {
                showError(e.getMessage());
            }
        }

        private void checkOut() {
            int row = table.getSelectedRow();
            if (row < 0) {
                showError("Pumili ng record sa table para i-check out.");
                return;
            }

            String id = model.getValueAt(row, 0).toString();
            String resId = model.getValueAt(row, 1).toString();
            String room = model.getValueAt(row, 3).toString();

            String updateSql = "UPDATE check_in_out SET check_out_time=?, status='CHECKED-OUT' WHERE id=?";
            String updateRoomSql = "UPDATE rooms SET status='AVAILABLE' WHERE room_number=?";
            String updateResSql = "UPDATE reservations SET status='CHECKED-OUT' WHERE reservation_id=?";

            try (Connection con = TestConnection.getConnection()) {
                con.setAutoCommit(false);
                try (PreparedStatement ps = con.prepareStatement(updateSql);
                     PreparedStatement psRoom = con.prepareStatement(updateRoomSql);
                     PreparedStatement psRes = con.prepareStatement(updateResSql)) {
                    ps.setString(1, nowTimestamp());
                    ps.setString(2, id);
                    ps.executeUpdate();

                    psRoom.setString(1, room);
                    psRoom.executeUpdate();

                    psRes.setString(1, resId);
                    psRes.executeUpdate();

                    con.commit();
                    loadRecords();
                    clearFields();
                    if (onDataChanged != null) onDataChanged.run();
                    JOptionPane.showMessageDialog(this, "Na-check out sa MySQL!");
                } catch (SQLException ex) {
                    con.rollback();
                    throw ex;
                } finally {
                    con.setAutoCommit(true);
                }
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

        private void showError(String msg) {
            JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Models ---
    static class Guest {
        private final String guestId, fullName, contactNumber, email, address;

        Guest(String guestId, String fullName, String contactNumber, String email, String address) {
            this.guestId = guestId;
            this.fullName = fullName;
            this.contactNumber = contactNumber;
            this.email = email;
            this.address = address;
        }

        String getGuestId() { return guestId; }
        String getFullName() { return fullName; }
        String getContactNumber() { return contactNumber; }
        String getEmail() { return email; }
        String getAddress() { return address; }

        boolean isValidContact() { return contactNumber != null && contactNumber.trim().length() >= 11; }
        boolean isValidEmail() { return email == null || email.isBlank() || (email.contains("@") && email.contains(".")); }
    }

    static class Room {
        private final String roomNumber, category, status;
        private final double price;

        Room(String roomNumber, String category, double price, String status) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.price = price;
            this.status = status;
        }

        String getRoomNumber() { return roomNumber; }
        String getCategory() { return category; }
        double getPrice() { return price; }
        String getStatus() { return status; }
    }

    static class Reservation {
        private final String reservationId, guestId, guestName, roomNumber, status;
        private final LocalDate checkInDate, checkOutDate;

        Reservation(String reservationId, String guestId, String guestName, String roomNumber,
                    LocalDate checkInDate, LocalDate checkOutDate, String status) {
            this.reservationId = reservationId;
            this.guestId = guestId;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
            this.status = status;
        }

        String getReservationId() { return reservationId; }
        String getGuestId() { return guestId; }
        String getGuestName() { return guestName; }
        String getRoomNumber() { return roomNumber; }
        LocalDate getCheckInDate() { return checkInDate; }
        LocalDate getCheckOutDate() { return checkOutDate; }
        String getStatus() { return status; }
        long getTotalNights() { return Math.max(1, ChronoUnit.DAYS.between(checkInDate, checkOutDate)); }
    }

    static class BillingRecords {
        private final String billingId, reservationId, guestName, roomNumber, paymentMethod, paymentStatus;
        private final int totalNights;
        private final double roomRate;

        BillingRecords(String billingId, String reservationId, String guestName, String roomNumber,
                       int totalNights, double roomRate, String paymentMethod, String paymentStatus) {
            this.billingId = billingId;
            this.reservationId = reservationId;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.totalNights = Math.max(1, totalNights);
            this.roomRate = roomRate;
            this.paymentMethod = paymentMethod;
            this.paymentStatus = paymentStatus;
        }

        String getBillingId() { return billingId; }
        String getReservationId() { return reservationId; }
        String getGuestName() { return guestName; }
        String getRoomNumber() { return roomNumber; }
        int getTotalNights() { return totalNights; }
        double getRoomRate() { return roomRate; }
        double getTotalAmount() { return totalNights * roomRate; }
        String getPaymentMethod() { return paymentMethod; }
        String getPaymentStatus() { return paymentStatus; }

        String getReceipt() {
            return """
                   ===== HOTEL RECEIPT =====
                   Billing ID: %s
                   Reservation ID: %s
                   Guest: %s
                   Room: %s
                   Nights: %d
                   Rate: %.2f
                   Total: %.2f
                   Payment: %s
                   Status: %s
                   ========================""".formatted(
                    billingId, reservationId, guestName, roomNumber,
                    totalNights, roomRate, getTotalAmount(), paymentMethod, paymentStatus
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}