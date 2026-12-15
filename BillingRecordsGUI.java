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
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        txtReservationId = new JTextField();
        txtGuestName = new JTextField();
        txtRoom = new JTextField();
        txtNights = new JTextField();
        txtRate = new JTextField();
        cmbPayment = new JComboBox<>(new String[]{"CASH", "CARD", "GCASH"});

        formPanel.add(new JLabel("Reservation ID:"));
        formPanel.add(txtReservationId);
        formPanel.add(new JLabel("Guest Name:"));
        formPanel.add(txtGuestName);
        formPanel.add(new JLabel("Room Number:"));
        formPanel.add(txtRoom);
        formPanel.add(new JLabel("Total Nights:"));
        formPanel.add(txtNights);
        formPanel.add(new JLabel("Room Rate:"));
        formPanel.add(txtRate);
        formPanel.add(new JLabel("Payment Method:"));
        formPanel.add(cmbPayment);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add Billing");
        JButton btnPaid = new JButton("Mark as Paid");
        JButton btnReceipt = new JButton("Print Receipt");
        JButton btnClear = new JButton("Clear");
        btnPanel.add(btnAdd);
        btnPanel.add(btnPaid);
        btnPanel.add(btnReceipt);
        btnPanel.add(btnClear);

        String[] columns = {"ID", "Reservation", "Guest", "Room", "Nights", "Rate", "Total", "Payment", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel top = new JPanel(new BorderLayout());
        top.add(formPanel, BorderLayout.CENTER);
        top.add(btnPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            try {
                if (txtGuestName.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Guest Name!");
                    return;
                }
                String id = "B" + String.format("%03d", counter++);
                int nights = Integer.parseInt(txtNights.getText().trim());
                double rate = Double.parseDouble(txtRate.getText().trim());
                BillingRecords b = new BillingRecords(id, txtReservationId.getText().trim(), txtGuestName.getText().trim(), txtRoom.getText().trim(), nights, rate, (String) cmbPayment.getSelectedItem());
                billingList.add(b);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Billing Added Successfully! ID: " + id);
                txtReservationId.setText("");
                txtGuestName.setText("");
                txtRoom.setText("");
                txtNights.setText("");
                txtRate.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Nights and Rate must be numbers!");
            }
        });

        btnPaid.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka billing sa table!");
                return;
            }
            BillingRecords b = billingList.get(row);
            b.markAsPaid();
            refreshTable();
            JOptionPane.showMessageDialog(this, "Marked as PAID!");
        });

        btnReceipt.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilia sa usa ka billing sa table!");
                return;
            }
            BillingRecords b = billingList.get(row);
            JOptionPane.showMessageDialog(this, b.getReceipt(), "Receipt", JOptionPane.INFORMATION_MESSAGE);
        });

        btnClear.addActionListener(e -> {
            txtReservationId.setText("");
            txtGuestName.setText("");
            txtRoom.setText("");
            txtNights.setText("");
            txtRate.setText("");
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
        return "===== HOTEL RECEIPT =====\n"
            + "Billing ID: " + billingId + "\n"
            + "Reservation ID: " + reservationId + "\n"
            + "Guest: " + guestName + "\n"
            + "Room: " + roomNumber + "\n"
            + "Nights: " + totalNights + "\n"
            + "Rate: " + roomRate + "\n"
            + "Total: " + getTotalAmount() + "\n"
            + "Payment: " + paymentMethod + "\n"
            + "Status: " + paymentStatus + "\n"
            + "========================";
    }
}