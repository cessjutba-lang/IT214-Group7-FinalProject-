import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class BillingRecordsGUI extends JFrame {
    private JTextField txtReservationId, txtGuestName, txtRoom, txtNights, txtRate;
    private JComboBox<String> cmbPayment;
    private JTable table;
    private DefaultTableModel model;
    private ArrayList<BillingRecords> billingList = new ArrayList<>();
    private int counter = 1;

    public BillingRecordsGUI() {
        setTitle("Billing - Hotel System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== HEADER DESIGN =====
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setBackground(new Color(25, 25, 112));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel lblTitle = new JLabel("💰 BILLING INFORMATION");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);
        add(headerPanel, BorderLayout.NORTH);

        // ===== MAIN PANEL =====
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        // ===== FORM DESIGN =====
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBackground(new Color(240, 240, 240));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        txtReservationId = new JTextField();
        txtGuestName = new JTextField();
        txtRoom = new JTextField();
        txtNights = new JTextField();
        txtRate = new JTextField();
        cmbPayment = new JComboBox<>(new String[]{"CASH", "CARD", "GCASH"});

        Font labelFont = new Font("Arial", Font.BOLD, 14);
        Font fieldFont = new Font("Arial", Font.PLAIN, 14);

        JLabel l1 = new JLabel("Reservation ID:"); l1.setFont(labelFont);
        JLabel l2 = new JLabel("Guest Name:"); l2.setFont(labelFont);
        JLabel l3 = new JLabel("Room Number:"); l3.setFont(labelFont);
        JLabel l4 = new JLabel("Total Nights:"); l4.setFont(labelFont);
        JLabel l5 = new JLabel("Room Rate:"); l5.setFont(labelFont);
        JLabel l6 = new JLabel("Payment Method:"); l6.setFont(labelFont);

        txtReservationId.setFont(fieldFont); txtGuestName.setFont(fieldFont);
        txtRoom.setFont(fieldFont); txtNights.setFont(fieldFont); txtRate.setFont(fieldFont);
        cmbPayment.setFont(fieldFont);

        formPanel.add(l1); formPanel.add(txtReservationId);
        formPanel.add(l2); formPanel.add(txtGuestName);
        formPanel.add(l3); formPanel.add(txtRoom);
        formPanel.add(l4); formPanel.add(txtNights);
        formPanel.add(l5); formPanel.add(txtRate);
        formPanel.add(l6); formPanel.add(cmbPayment);

        // ===== BUTTONS DESIGN =====
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setBackground(new Color(240, 240, 240));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));

        JButton btnAdd = new JButton("Add Billing");
        JButton btnPaid = new JButton("Mark as Paid");
        JButton btnReceipt = new JButton("Print Receipt");
        JButton btnClear = new JButton("Clear");

        btnAdd.setBackground(new Color(34, 139, 34)); btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Arial", Font.BOLD, 14)); btnAdd.setPreferredSize(new Dimension(150, 40));

        btnPaid.setBackground(new Color(30, 144, 255)); btnPaid.setForeground(Color.WHITE);
        btnPaid.setFont(new Font("Arial", Font.BOLD, 14)); btnPaid.setPreferredSize(new Dimension(150, 40));

        btnReceipt.setBackground(new Color(255, 165, 0)); btnReceipt.setForeground(Color.WHITE);
        btnReceipt.setFont(new Font("Arial", Font.BOLD, 14)); btnReceipt.setPreferredSize(new Dimension(150, 40));

        btnClear.setBackground(Color.GRAY); btnClear.setForeground(Color.WHITE);
        btnClear.setFont(new Font("Arial", Font.BOLD, 14)); btnClear.setPreferredSize(new Dimension(130, 40));

        btnPanel.add(btnAdd); btnPanel.add(btnPaid); btnPanel.add(btnReceipt); btnPanel.add(btnClear);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(240, 240, 240));
        top.add(formPanel, BorderLayout.CENTER);
        top.add(btnPanel, BorderLayout.SOUTH);
        mainPanel.add(top, BorderLayout.NORTH);

        // ===== TABLE DESIGN =====
        String[] columns = {"ID", "Reservation", "Guest", "Room", "Nights", "Rate", "Total", "Payment", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(25, 25, 112));
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(25, 25, 112), 2), "Billing Records Display"));
        mainPanel.add(scroll, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // ===== ADD - FIXED! =====
        btnAdd.addActionListener(e -> {
            try {
                if (txtGuestName.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Guest Name!");
                    return;
                }
                int nights = Integer.parseInt(txtNights.getText().trim());
                double rate = Double.parseDouble(txtRate.getText().trim());
                if (nights <= 0 || rate <= 0) {
                    JOptionPane.showMessageDialog(this, "Nights and Rate dapat mas dako sa 0!");
                    return;
                }
                String id = "B" + String.format("%03d", counter++);
                BillingRecords b = new BillingRecords(id, txtReservationId.getText().trim(), txtGuestName.getText().trim(), txtRoom.getText().trim(), nights, rate, (String) cmbPayment.getSelectedItem());
                billingList.add(b);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Billing Added Successfully! ID: " + id);
                txtReservationId.setText(""); txtGuestName.setText(""); txtRoom.setText(""); txtNights.setText(""); txtRate.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nights and Rate must be numbers!");
            }
        });

        btnPaid.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilia sa usa ka billing sa table!"); return; }
            BillingRecords b = billingList.get(row);
            b.markAsPaid();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Marked as PAID!");
        });

        btnReceipt.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Pilia sa usa ka billing sa table!"); return; }
            BillingRecords b = billingList.get(row);
            JOptionPane.showMessageDialog(this, b.getReceipt(), "Receipt", JOptionPane.INFORMATION_MESSAGE);
        });

        btnClear.addActionListener(e -> {
            txtReservationId.setText(""); txtGuestName.setText(""); txtRoom.setText(""); txtNights.setText(""); txtRate.setText("");
            table.clearSelection();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtReservationId.setText(String.valueOf(model.getValueAt(row, 1)));
                txtGuestName.setText(String.valueOf(model.getValueAt(row, 2)));
                txtRoom.setText(String.valueOf(model.getValueAt(row, 3)));
                txtNights.setText(String.valueOf(model.getValueAt(row, 4)));
                txtRate.setText(String.valueOf(model.getValueAt(row, 5)));
                cmbPayment.setSelectedItem(String.valueOf(model.getValueAt(row, 7)));
            }
        });
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (BillingRecords b : billingList) {
            model.addRow(new Object[]{b.getBillingId(), b.getReservationId(), b.getGuestName(), b.getRoomNumber(), b.getTotalNights(), b.getRoomRate(), b.getTotalAmount(), b.getPaymentMethod(), b.getPaymentStatus()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BillingRecordsGUI().setVisible(true));
    }
}

// BILLINGRECORDS - SA UBOS NA! DILI NA UNA!
class BillingRecords {
    private String billingId;
    private String reservationId;
    private String guestName;
    private String roomNumber;
    private int totalNights;
    private double roomRate;
    private String paymentMethod;
    private String paymentStatus;

    public BillingRecords(String billingId, String reservationId, String guestName, String roomNumber, int totalNights, double roomRate, String paymentMethod) {
        this.billingId = billingId;
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomNumber = roomNumber;
        this.totalNights = totalNights;
        this.roomRate = roomRate;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "UNPAID";
    }

    public String getBillingId() { return billingId; }
    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomNumber() { return roomNumber; }
    public int getTotalNights() { return totalNights; }
    public double getRoomRate() { return roomRate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public double getTotalAmount() { return totalNights * roomRate; }
    public void markAsPaid() { paymentStatus = "PAID"; }
    public String getReceipt() {
        return "===== HOTEL RECEIPT =====\n" +
               "Billing ID: " + billingId + "\n" +
               "Reservation ID: " + reservationId + "\n" +
               "Guest: " + guestName + "\n" +
               "Room: " + roomNumber + "\n" +
               "Nights: " + totalNights + "\n" +
               "Rate: " + roomRate + "\n" +
               "Total: " + getTotalAmount() + "\n" +
               "Payment: " + paymentMethod + "\n" +
               "Status: " + paymentStatus + "\n" +
               "========================";
    }
}