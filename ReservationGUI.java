import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReservationGUI extends JFrame {
    private JTextField txtGuestName, txtRoom, txtCheckIn, txtCheckOut;
    private JTable table;
    private DefaultTableModel model;
    private ArrayList<Reservation> list = new ArrayList<>();
    private int counter = 1;

    public ReservationGUI() {
        setTitle("Reservation - Hotel System");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtGuestName = new JTextField();
        txtRoom = new JTextField();
        txtCheckIn = new JTextField("2026-12-15");
        txtCheckOut = new JTextField("2026-12-17");

        inputPanel.add(new JLabel("Guest Name:"));
        inputPanel.add(txtGuestName);
        inputPanel.add(new JLabel("Room Number:"));
        inputPanel.add(txtRoom);
        inputPanel.add(new JLabel("Check-In (YYYY-MM-DD):"));
        inputPanel.add(txtCheckIn);
        inputPanel.add(new JLabel("Check-Out (YYYY-MM-DD):"));
        inputPanel.add(txtCheckOut);

        JPanel buttonPanel = new JPanel();
        JButton btnCreate = new JButton("Create Reservation");
        JButton btnCheckIn = new JButton("Check-In");
        JButton btnCheckOut = new JButton("Check-Out");
        JButton btnCancel = new JButton("Cancel");
        JButton btnClear = new JButton("Clear");

        buttonPanel.add(btnCreate);
        buttonPanel.add(btnCheckIn);
        buttonPanel.add(btnCheckOut);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnClear);

        String[] columns = {"ID", "Guest", "Room", "Check-In", "Check-Out", "Nights", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(inputPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnCreate.addActionListener(e -> {
            try {
                String id = "R" + String.format("%03d", counter++);
                LocalDate in = LocalDate.parse(txtCheckIn.getText());
                LocalDate out = LocalDate.parse(txtCheckOut.getText());

                for (Reservation r : list) {
                    if (r.getRoomNumber().equals(txtRoom.getText()) && !r.getStatus().equals("CANCELLED") && r.isOverlapping(in, out)) {
                        JOptionPane.showMessageDialog(this, "Room " + txtRoom.getText() + " is already booked on those dates!");
                        return;
                    }
                }

                Reservation r = new Reservation(id, "G001", txtGuestName.getText(), txtRoom.getText(), in, out);
                list.add(r);
                refreshTable();
                txtGuestName.setText("");
                txtRoom.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Sayop ang date! Gamita YYYY-MM-DD");
            }
        });

        btnCheckIn.addActionListener(e -> updateSelected("CHECKED-IN"));
        btnCheckOut.addActionListener(e -> updateSelected("CHECKED-OUT"));
        btnCancel.addActionListener(e -> updateSelected("CANCELLED"));
        btnClear.addActionListener(e -> {
            txtGuestName.setText("");
            txtRoom.setText("");
        });
    }

    private void updateSelected(String action) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilia sa usa ka reservation sa table!");
            return;
        }
        Reservation r = list.get(row);
        if (action.equals("CHECKED-IN")) r.checkIn();
        if (action.equals("CHECKED-OUT")) r.checkOut();
        if (action.equals("CANCELLED")) r.cancelReservation();
        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Reservation r : list) {
            model.addRow(new Object[]{r.getReservationId(), r.getGuestName(), r.getRoomNumber(), r.getCheckInDate(), r.getCheckOutDate(), r.getTotalNights(), r.getStatus()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReservationGUI().setVisible(true));
    }
}
