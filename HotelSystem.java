import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class HotelSystem extends JFrame {

    static class Room {
        private String roomNumber;
        private String category;
        private double price;
        private String status;

        public Room(String roomNumber, String category, double price, String status) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.price = price;
            this.status = status;
        }

        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getRecordDetails() {
            return String.format("Room %s [%s | PHP %.2f | %s]", roomNumber, category, price, status);
        }
    }

    static class Guest {
        private int guestId;
        private String name;
        private String contact;
        private String email;
        private String address;

        public Guest(int guestId, String name, String contact, String email, String address) {
            this.guestId = guestId;
            this.name = name;
            this.contact = contact;
            this.email = email;
            this.address = address;
        }

        public int getGuestId() { return guestId; }
        public String getName() { return name; }
        public String getContact() { return contact; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }

        public String getInfo() {
            return "Guest ID: " + guestId + " | Name: " + name + " | Contact: " + contact
                 + " | Email: " + email + " | Address: " + address;
        }
    }

    static class Reservation {
        private String reservationId;
        private String guestId;
        private String guestName;
        private String roomNumber;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private String status;

        public Reservation(String reservationId, String guestId, String guestName, String roomNumber, LocalDate checkInDate, LocalDate checkOutDate) {
            this.reservationId = reservationId;
            this.guestId = guestId;
            this.guestName = guestName;
            this.roomNumber = roomNumber;
            this.checkInDate = checkInDate;
            this.checkOutDate = checkOutDate;
            this.status = "CONFIRMED";
        }

        public String getReservationId() { return reservationId; }
        public String getGuestId() { return guestId; }
        public String getGuestName() { return guestName; }
        public String getRoomNumber() { return roomNumber; }
        public LocalDate getCheckInDate() { return checkInDate; }
        public LocalDate getCheckOutDate() { return checkOutDate; }
        public String getStatus() { return status; }

        public long getTotalNights() {
            long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
            return Math.max(nights, 1);
        }

        public void checkIn() { this.status = "CHECKED-IN"; }
        public void checkOut() { this.status = "CHECKED-OUT"; }
        public void cancelReservation() { this.status = "CANCELLED"; }
    }

    static class BillingRecords {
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
        public void markAsPaid() { this.paymentStatus = "PAID"; }

        public String formatReceipt() {
            return "===== HOTEL RECEIPT =====\n"
                 + "Billing ID: " + billingId + "\n"
                 + "Reservation ID: " + reservationId + "\n"
                 + "Guest: " + guestName + "\n"
                 + "Room: " + roomNumber + "\n"
                 + "Nights: " + totalNights + "\n"
                 + "Rate: " + String.format("%.2f", roomRate) + "\n"
                 + "Total: " + String.format("%.2f", getTotalAmount()) + "\n"
                 + "Payment: " + paymentMethod + "\n"
                 + "Status: " + paymentStatus + "\n"
                 + "========================";
        }
    }

    private final ArrayList<Room> rooms = new ArrayList<>();
    private final ArrayList<Guest> guests = new ArrayList<>();
    private final ArrayList<Reservation> reservations = new ArrayList<>();
    private final ArrayList<BillingRecords> billings = new ArrayList<>();
    private final ArrayList<String> history = new ArrayList<>();

    private JTable roomTable;
    private DefaultTableModel roomModel;
    private JTable guestTable;
    private DefaultTableModel guestModel;
    private JTable reservationTable;
    private DefaultTableModel reservationModel;
    private JTable billingTable;
    private DefaultTableModel billingModel;

    private JTextArea dashboardActivityArea;
    private JTabbedPane centerTabs;

    private JTextField roomNumberField;
    private JTextField priceField;
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JComboBox<String> statusBox;
    private JComboBox<String> filterBox;

    private JTextField guestIdField;
    private JTextField guestNameField;
    private JTextField guestContactField;
    private JTextField guestEmailField;
    private JTextField guestAddressField;

    private JTextField resGuestIdField;
    private JTextField resGuestNameField;
    private JTextField resRoomField;
    private JTextField resNightsField;
    private JComboBox<String> paymentMethodBox;

    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel maintenanceLabel;

    private int selectedRoomIndex = -1;
    private int billingCounter = 1;
    private int reservationCounter = 1;

    private final String[] categories = {"Single", "Double", "Deluxe", "Family", "Suite"};
    private final double[] defaultPrices = {1200.0, 1800.0, 2500.0, 3500.0, 5000.0};
    private final String[] statuses = {"Available", "Occupied", "Maintenance"};

    private final Color NAVY = new Color(25, 45, 75);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color BLUE = new Color(45, 105, 170);
    private final Color GREEN = new Color(35, 145, 95);
    private final Color RED = new Color(195, 65, 65);
    private final Color ORANGE = new Color(220, 155, 45);

    public HotelSystem() {
        setTitle("Grand Hotel Management System");
        setSize(1240, 760);
        setMinimumSize(new Dimension(1000, 640));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        seedInitialRooms();
        showLogin();
    }

    private void seedInitialRooms() {
        if (rooms.isEmpty()) {
            rooms.add(new Room("101", "Single", 1200.0, "Available"));
            rooms.add(new Room("102", "Double", 1800.0, "Available"));
            rooms.add(new Room("103", "Deluxe", 2500.0, "Available"));
            rooms.add(new Room("104", "Family", 3500.0, "Available"));
            rooms.add(new Room("105", "Suite", 5000.0, "Available"));
        }
    }

    private ActionListener withDashboardListener(String actionName, ActionListener customAction) {
        return e -> {
            recordDashboardEvent(actionName);
            if (customAction != null) {
                customAction.actionPerformed(e);
            }
        };
    }

    private void recordDashboardEvent(String eventText) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = timestamp + " | " + eventText;
        history.add(entry);
        if (dashboardActivityArea != null) {
            dashboardActivityArea.append(entry + "\n");
            dashboardActivityArea.setCaretPosition(dashboardActivityArea.getDocument().getLength());
        }
    }

    private void refreshDashboardActivityArea() {
        if (dashboardActivityArea == null) return;
        if (history.isEmpty()) {
            dashboardActivityArea.setText("[No dashboard actions recorded yet.]\n");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String item : history) {
                sb.append(item).append("\n");
            }
            dashboardActivityArea.setText(sb.toString());
            dashboardActivityArea.setCaretPosition(dashboardActivityArea.getDocument().getLength());
        }
    }

    private void showLogin() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(NAVY);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(380, 430));

        JLabel title = new JLabel("HOTEL");
        title.setFont(new Font("Arial", Font.BOLD, 35));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel userLbl = new JLabel("Username");
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField userField = new JTextField();
        userField.setMaximumSize(new Dimension(300, 40));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = new JLabel("Password");
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField passField = new JPasswordField();
        passField.setMaximumSize(new Dimension(300, 40));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = createActionButton("LOGIN", BLUE);
        loginBtn.setMaximumSize(new Dimension(300, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hint = new JLabel("Default: admin / admin123");
        hint.setForeground(Color.GRAY);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(5));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(35));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(7));
        card.add(userField);
        card.add(Box.createVerticalStrut(15));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(7));
        card.add(passField);
        card.add(Box.createVerticalStrut(25));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(20));
        card.add(hint);

        loginBtn.addActionListener(e -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (u.equals("admin") && p.equals("admin123")) {
                passField.setText("");
                showDashboard();
                recordDashboardEvent("Administrator logged in");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        passField.addActionListener(e -> loginBtn.doClick());

        root.add(card);
        setContentPane(root);
        revalidate();
        repaint();
    }

    private void showDashboard() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel brand = new JLabel("GRAND HOTEL");
        brand.setFont(new Font("Arial", Font.BOLD, 23));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel menuLbl = new JLabel("MAIN MENU");
        menuLbl.setForeground(Color.LIGHT_GRAY);
        menuLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton dashBtn = createMenuButton("Dashboard");
        JButton roomBtn = createMenuButton("Room Management");
        JButton guestBtn = createMenuButton("Guest Management");
        JButton resBtn = createMenuButton("Reservations & Billing");
        JButton historyBtn = createMenuButton("Activity History");
        JButton reportBtn = createMenuButton("Generate Report");
        JButton logoutBtn = createMenuButton("Logout");

        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(30));
        sidebar.add(menuLbl);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(dashBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(roomBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(guestBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(resBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(historyBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(reportBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(16, 25, 16, 25));

        JLabel headerTitle = new JLabel("Hotel Management Dashboard");
        headerTitle.setFont(new Font("Arial", Font.BOLD, 24));
        headerTitle.setForeground(NAVY);

        JLabel roleLbl = new JLabel("Administrator");
        roleLbl.setFont(new Font("Arial", Font.BOLD, 14));

        header.add(headerTitle, BorderLayout.WEST);
        header.add(roleLbl, BorderLayout.EAST);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        cardsPanel.setBackground(BACKGROUND);
        totalLabel = new JLabel("Total Rooms: 0");
        availableLabel = new JLabel("Available: 0");
        occupiedLabel = new JLabel("Occupied: 0");
        maintenanceLabel = new JLabel("Maintenance: 0");

        cardsPanel.add(createCard(totalLabel, BLUE));
        cardsPanel.add(createCard(availableLabel, GREEN));
        cardsPanel.add(createCard(occupiedLabel, ORANGE));
        cardsPanel.add(createCard(maintenanceLabel, RED));

        centerTabs = new JTabbedPane();
        centerTabs.addTab("Rooms", buildRoomTab());
        centerTabs.addTab("Guests", buildGuestTab());
        centerTabs.addTab("Reservations & Billing", buildReservationAndBillingTab());

        dashboardActivityArea = new JTextArea(6, 60);
        dashboardActivityArea.setEditable(false);
        dashboardActivityArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane activityScroll = new JScrollPane(dashboardActivityArea);
        activityScroll.setBorder(BorderFactory.createTitledBorder("Dashboard Action Listener (Live Activity Feed)"));

        JPanel midStack = new JPanel(new BorderLayout(10, 10));
        midStack.setBackground(BACKGROUND);
        midStack.add(centerTabs, BorderLayout.CENTER);
        midStack.add(activityScroll, BorderLayout.SOUTH);

        JPanel dashBody = new JPanel(new BorderLayout(12, 12));
        dashBody.setBackground(BACKGROUND);
        dashBody.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        dashBody.add(cardsPanel, BorderLayout.NORTH);
        dashBody.add(midStack, BorderLayout.CENTER);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.add(header, BorderLayout.NORTH);
        contentWrapper.add(dashBody, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentWrapper, BorderLayout.CENTER);

        dashBtn.addActionListener(withDashboardListener("Navigated to Dashboard overview", e -> {
            centerTabs.setSelectedIndex(0);
            updateDashboard();
            displayRooms();
        }));
        roomBtn.addActionListener(withDashboardListener("Opened Room Management tab", e -> {
            centerTabs.setSelectedIndex(0);
            displayRooms();
        }));
        guestBtn.addActionListener(withDashboardListener("Opened Guest Management tab", e -> {
            centerTabs.setSelectedIndex(1);
            refreshGuestTable();
        }));
        resBtn.addActionListener(withDashboardListener("Opened Reservations & Billing tab", e -> {
            centerTabs.setSelectedIndex(2);
            refreshReservationTable();
            refreshBillingTable();
        }));
        historyBtn.addActionListener(withDashboardListener("Viewed full Activity History", e -> showHistory()));
        reportBtn.addActionListener(withDashboardListener("Triggered Report Export", e -> exportReport()));
        logoutBtn.addActionListener(withDashboardListener("Clicked Logout", e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                selectedRoomIndex = -1;
                showLogin();
            }
        }));

        setContentPane(root);
        displayRooms();
        updateDashboard();
        refreshDashboardActivityArea();
        revalidate();
        repaint();
    }

    private JPanel buildRoomTab() {
        roomModel = new DefaultTableModel(new String[]{"Room Number", "Category", "Price (PHP)", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        roomTable = new JTable(roomModel);
        roomTable.setRowHeight(30);
        roomTable.setFont(new Font("Arial", Font.PLAIN, 13));
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.setSelectionBackground(new Color(210, 225, 245));
        roomTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        roomTable.getTableHeader().setBackground(NAVY);
        roomTable.getTableHeader().setForeground(Color.WHITE);
        roomTable.getTableHeader().setPreferredSize(new Dimension(0, 34));
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRoom();
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Room Information"));
        form.setPreferredSize(new Dimension(330, 0));

        roomNumberField = new JTextField();
        priceField = new JTextField(String.format("%.2f", defaultPrices[0]));
        categoryBox = new JComboBox<>(categories);
        statusBox = new JComboBox<>(statuses);

        categoryBox.addActionListener(withDashboardListener("Changed Room Category selection", e -> applyCategoryDefaultPrice()));

        form.add(new JLabel("Room Number:"));
        form.add(roomNumberField);
        form.add(new JLabel("Room Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Room Price (PHP):"));
        form.add(priceField);
        form.add(new JLabel("Room Status:"));
        form.add(statusBox);

        JButton addBtn = createActionButton("Add Room", GREEN);
        JButton updBtn = createActionButton("Update", BLUE);
        JButton delBtn = createActionButton("Delete", RED);
        JButton clrBtn = createActionButton("Clear", Color.GRAY);

        form.add(addBtn);
        form.add(updBtn);
        form.add(delBtn);
        form.add(clrBtn);

        addBtn.addActionListener(withDashboardListener("Clicked Add Room", e -> addRoom()));
        updBtn.addActionListener(withDashboardListener("Clicked Update Room", e -> updateRoom()));
        delBtn.addActionListener(withDashboardListener("Clicked Delete Room", e -> deleteRoom()));
        clrBtn.addActionListener(withDashboardListener("Clicked Clear Room Form", e -> clearRoomForm()));

        searchField = new JTextField(15);
        filterBox = new JComboBox<>(new String[]{
            "All Rooms", "Single", "Double", "Deluxe", "Family", "Suite", "Available", "Occupied", "Maintenance"
        });
        JButton searchBtn = createActionButton("Search", BLUE);
        JButton refreshBtn = createActionButton("Refresh", Color.GRAY);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(Color.WHITE);
        toolbar.add(new JLabel("Search Room:"));
        toolbar.add(searchField);
        toolbar.add(searchBtn);
        toolbar.add(new JLabel("Filter:"));
        toolbar.add(filterBox);
        toolbar.add(refreshBtn);

        searchBtn.addActionListener(withDashboardListener("Searched rooms", e -> displayRooms()));
        searchField.addActionListener(withDashboardListener("Submitted room search", e -> displayRooms()));
        filterBox.addActionListener(withDashboardListener("Filtered rooms", e -> displayRooms()));
        refreshBtn.addActionListener(withDashboardListener("Refreshed room list", e -> {
            searchField.setText("");
            filterBox.setSelectedIndex(0);
            displayRooms();
            clearRoomForm();
        }));

        JPanel left = new JPanel(new BorderLayout(5, 8));
        left.setBackground(Color.WHITE);
        left.add(toolbar, BorderLayout.NORTH);
        left.add(new JScrollPane(roomTable), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.add(left, BorderLayout.CENTER);
        panel.add(form, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildGuestTab() {
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Guest Information"));

        guestIdField = new JTextField();
        guestNameField = new JTextField();
        guestContactField = new JTextField();
        guestEmailField = new JTextField();
        guestAddressField = new JTextField();

        JButton addGuestBtn = createActionButton("Add Guest", NAVY);
        JButton clearGuestBtn = createActionButton("Clear", RED);

        form.add(new JLabel("Guest ID:"));
        form.add(guestIdField);
        form.add(new JLabel("Name:"));
        form.add(guestNameField);
        form.add(new JLabel("Contact:"));
        form.add(guestContactField);
        form.add(new JLabel("Email:"));
        form.add(guestEmailField);
        form.add(new JLabel("Address:"));
        form.add(guestAddressField);
        form.add(addGuestBtn);
        form.add(clearGuestBtn);

        guestModel = new DefaultTableModel(new String[]{"Guest ID", "Name", "Contact", "Email", "Address"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        guestTable = new JTable(guestModel);
        guestTable.setRowHeight(28);

        addGuestBtn.addActionListener(withDashboardListener("Added a guest", e -> addGuestRecord()));
        clearGuestBtn.addActionListener(withDashboardListener("Cleared guest form", e -> clearGuestForm()));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(guestTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReservationAndBillingTab() {
        JPanel topForm = new JPanel(new GridLayout(3, 4, 8, 8));
        topForm.setBackground(Color.WHITE);
        topForm.setBorder(BorderFactory.createTitledBorder("Reservation & Billing Entry"));

        resGuestIdField = new JTextField("G001");
        resGuestNameField = new JTextField();
        resRoomField = new JTextField("101");
        resNightsField = new JTextField("1");
        paymentMethodBox = new JComboBox<>(new String[]{"CASH", "CARD", "GCASH"});

        JButton createResBtn = createActionButton("Book & Bill", GREEN);
        JButton checkOutBtn = createActionButton("Check Out", ORANGE);
        JButton paidBtn = createActionButton("Mark Paid", BLUE);
        JButton receiptBtn = createActionButton("Receipt", NAVY);

        topForm.add(new JLabel("Guest ID:"));
        topForm.add(resGuestIdField);
        topForm.add(new JLabel("Guest Name:"));
        topForm.add(resGuestNameField);
        topForm.add(new JLabel("Room Number:"));
        topForm.add(resRoomField);
        topForm.add(new JLabel("Total Nights:"));
        topForm.add(resNightsField);
        topForm.add(new JLabel("Payment:"));
        topForm.add(paymentMethodBox);
        topForm.add(createResBtn);

        JPanel actionStrip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionStrip.setBackground(Color.WHITE);
        actionStrip.add(checkOutBtn);
        actionStrip.add(paidBtn);
        actionStrip.add(receiptBtn);
        topForm.add(actionStrip);

        reservationModel = new DefaultTableModel(
            new String[]{"Res ID", "Guest", "Room", "Check-In", "Check-Out", "Nights", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        reservationTable = new JTable(reservationModel);

        billingModel = new DefaultTableModel(
            new String[]{"Billing ID", "Res ID", "Guest", "Room", "Nights", "Rate", "Total", "Method", "Status"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        billingTable = new JTable(billingModel);

        createResBtn.addActionListener(withDashboardListener("Created reservation & billing record", e -> createReservationAndBilling()));
        checkOutBtn.addActionListener(withDashboardListener("Checked out selected reservation", e -> checkOutSelectedReservation()));
        paidBtn.addActionListener(withDashboardListener("Marked selected billing as PAID", e -> markSelectedBillingPaid()));
        receiptBtn.addActionListener(withDashboardListener("Printed receipt for selected billing", e -> showSelectedReceipt()));

        JSplitPane split = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT,
            new JScrollPane(reservationTable),
            new JScrollPane(billingTable)
        );
        split.setResizeWeight(0.45);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);
        panel.add(topForm, BorderLayout.NORTH);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private void applyCategoryDefaultPrice() {
        if (selectedRoomIndex == -1 && priceField != null && categoryBox != null) {
            String current = priceField.getText().trim();
            boolean isDefault = current.isEmpty();
            if (!isDefault) {
                for (double dp : defaultPrices) {
                    if (current.equals(String.format("%.2f", dp))
                        || current.equals(String.valueOf(dp))
                        || current.equals(String.valueOf((int) dp))) {
                        isDefault = true;
                        break;
                    }
                }
            }
            if (isDefault) {
                int idx = categoryBox.getSelectedIndex();
                if (idx >= 0 && idx < defaultPrices.length) {
                    priceField.setText(String.format("%.2f", defaultPrices[idx]));
                }
            }
        }
    }

    private double parsePrice(String raw) throws NumberFormatException {
        String cleaned = raw.replaceAll("(?i)^php\\s*", "").replace("₱", "").replace(",", "").trim();
        if (cleaned.isEmpty()) throw new NumberFormatException("Empty price");
        double val = Double.parseDouble(cleaned);
        if (!Double.isFinite(val) || val <= 0.0) throw new NumberFormatException("Non-positive price");
        return val;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(190, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(38, 65, 100));
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        return btn;
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(105, 34));
        return btn;
    }

    private JPanel createCard(JLabel label, Color bg) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 8));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(label, BorderLayout.CENTER);
        return card;
    }

    private void addRoom() {
        try {
            String num = roomNumberField.getText().trim();
            String cat = (String) categoryBox.getSelectedItem();
            String stat = (String) statusBox.getSelectedItem();
            String priceText = priceField.getText().trim();
            if (num.isEmpty() || priceText.isEmpty()) {
                showError("Please complete all room information.");
                return;
            }
            double price = parsePrice(priceText);
            if (findRoom(num) != null) {
                showError("Room number already exists.");
                return;
            }
            Room r = new Room(num, cat, price, stat);
            rooms.add(r);
            recordDashboardEvent("Added: " + r.getRecordDetails());
            displayRooms();
            updateDashboard();
            clearRoomForm();
            JOptionPane.showMessageDialog(this, "Room added successfully!");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid positive room price (e.g., 1500 or 1500.00).");
        }
    }

    private void updateRoom() {
        if (selectedRoomIndex < 0 || selectedRoomIndex >= rooms.size()) {
            showError("Please select a room from the table.");
            return;
        }
        try {
            Room target = rooms.get(selectedRoomIndex);
            String num = roomNumberField.getText().trim();
            String cat = (String) categoryBox.getSelectedItem();
            String stat = (String) statusBox.getSelectedItem();
            String priceText = priceField.getText().trim();
            if (num.isEmpty() || priceText.isEmpty()) {
                showError("Please complete all room information.");
                return;
            }
            Room dup = findRoom(num);
            if (dup != null && dup != target) {
                showError("Another room already uses that room number.");
                return;
            }
            double price = parsePrice(priceText);
            String before = target.getRecordDetails();
            target.setRoomNumber(num);
            target.setCategory(cat);
            target.setPrice(price);
            target.setStatus(stat);
            recordDashboardEvent("Updated: " + before + " -> " + target.getRecordDetails());
            displayRooms();
            updateDashboard();
            clearRoomForm();
            JOptionPane.showMessageDialog(this, "Room updated successfully!");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid positive room price (e.g., 1500 or 1500.00).");
        }
    }

    private void deleteRoom() {
        if (selectedRoomIndex < 0 || selectedRoomIndex >= rooms.size()) {
            showError("Please select a room to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this room?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            Room removed = rooms.remove(selectedRoomIndex);
            recordDashboardEvent("Deleted: " + removed.getRecordDetails());
            displayRooms();
            updateDashboard();
            clearRoomForm();
            JOptionPane.showMessageDialog(this, "Room deleted successfully!");
        }
    }

    private void addGuestRecord() {
        try {
            int id = Integer.parseInt(guestIdField.getText().trim());
            String name = guestNameField.getText().trim();
            String contact = guestContactField.getText().trim();
            String email = guestEmailField.getText().trim();
            String address = guestAddressField.getText().trim();

            if (name.isEmpty()) {
                showError("Please enter guest name!");
                return;
            }
            if (name.matches(".*\\d.*")) {
                showError("Name should not contain numbers!");
                return;
            }
            for (Guest g : guests) {
                if (g.getGuestId() == id) {
                    showError("Guest ID already exists!");
                    return;
                }
            }
            Guest guest = new Guest(id, name, contact, email, address);
            guests.add(guest);
            refreshGuestTable();
            recordDashboardEvent("Guest added: " + guest.getInfo());
            clearGuestForm();
            JOptionPane.showMessageDialog(this, "Guest added successfully!");
        } catch (NumberFormatException ex) {
            showError("Guest ID must be a valid number!");
        }
    }

    private void createReservationAndBilling() {
        try {
            String guestId = resGuestIdField.getText().trim();
            String guestName = resGuestNameField.getText().trim();
            String roomNum = resRoomField.getText().trim();
            int nights = Integer.parseInt(resNightsField.getText().trim());
            String method = (String) paymentMethodBox.getSelectedItem();

            if (guestName.isEmpty() || roomNum.isEmpty() || nights <= 0) {
                showError("Please enter valid guest name, room number, and nights.");
                return;
            }
            Room room = findRoom(roomNum);
            if (room == null) {
                showError("Room number not found.");
                return;
            }

            LocalDate checkIn = LocalDate.now();
            LocalDate checkOut = checkIn.plusDays(nights);
            String resId = "R" + String.format("%03d", reservationCounter++);

            Reservation res = new Reservation(resId, guestId.isEmpty() ? "G000" : guestId, guestName, roomNum, checkIn, checkOut);
            res.checkIn();
            reservations.add(res);
            room.setStatus("Occupied");

            String billId = "B" + String.format("%03d", billingCounter++);
            BillingRecords bill = new BillingRecords(billId, resId, guestName, roomNum, nights, room.getPrice(), method);
            billings.add(bill);

            refreshReservationTable();
            refreshBillingTable();
            displayRooms();
            updateDashboard();
            recordDashboardEvent("Booked " + resId + " & Billing " + billId + " for " + guestName + " (Room " + roomNum + ")");
            JOptionPane.showMessageDialog(this, "Reservation and Billing created!\nBilling ID: " + billId);
        } catch (NumberFormatException ex) {
            showError("Total nights must be a positive integer.");
        }
    }

    private void checkOutSelectedReservation() {
        int row = reservationTable.getSelectedRow();
        if (row < 0 || row >= reservations.size()) {
            showError("Select a reservation row first.");
            return;
        }
        Reservation res = reservations.get(row);
        if ("CHECKED-OUT".equals(res.getStatus())) {
            showError("Reservation is already checked out.");
            return;
        }
        res.checkOut();
        Room room = findRoom(res.getRoomNumber());
        if (room != null) {
            room.setStatus("Available");
        }
        refreshReservationTable();
        displayRooms();
        updateDashboard();
        recordDashboardEvent("Checked out " + res.getReservationId() + " (Room " + res.getRoomNumber() + " now Available)");
        JOptionPane.showMessageDialog(this, "Guest " + res.getGuestName() + " checked out!");
    }

    private void markSelectedBillingPaid() {
        int row = billingTable.getSelectedRow();
        if (row < 0 || row >= billings.size()) {
            showError("Select a billing row first.");
            return;
        }
        BillingRecords bill = billings.get(row);
        bill.markAsPaid();
        refreshBillingTable();
        recordDashboardEvent("Marked Billing " + bill.getBillingId() + " as PAID");
        JOptionPane.showMessageDialog(this, "Billing " + bill.getBillingId() + " marked as PAID!");
    }

    private void showSelectedReceipt() {
        int row = billingTable.getSelectedRow();
        if (row < 0 || row >= billings.size()) {
            showError("Select a billing row first.");
            return;
        }
        BillingRecords bill = billings.get(row);
        JOptionPane.showMessageDialog(this, bill.formatReceipt(), "Receipt - " + bill.getBillingId(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void displayRooms() {
        if (roomModel == null) return;
        roomModel.setRowCount(0);
        String query = searchField.getText().trim().toLowerCase();
        String filter = (String) filterBox.getSelectedItem();

        for (Room r : rooms) {
            boolean matchesSearch = query.isEmpty() || r.getRoomNumber().toLowerCase().contains(query);
            boolean matchesFilter = "All Rooms".equals(filter)
                || r.getCategory().equals(filter)
                || r.getStatus().equals(filter);
            if (matchesSearch && matchesFilter) {
                roomModel.addRow(new Object[]{
                    r.getRoomNumber(), r.getCategory(), String.format("%.2f", r.getPrice()), r.getStatus()
                });
            }
        }
        selectedRoomIndex = -1;
    }

    private void refreshGuestTable() {
        if (guestModel == null) return;
        guestModel.setRowCount(0);
        for (Guest g : guests) {
            guestModel.addRow(new Object[]{g.getGuestId(), g.getName(), g.getContact(), g.getEmail(), g.getAddress()});
        }
    }

    private void refreshReservationTable() {
        if (reservationModel == null) return;
        reservationModel.setRowCount(0);
        for (Reservation r : reservations) {
            reservationModel.addRow(new Object[]{
                r.getReservationId(), r.getGuestName(), r.getRoomNumber(),
                r.getCheckInDate(), r.getCheckOutDate(), r.getTotalNights(), r.getStatus()
            });
        }
    }

    private void refreshBillingTable() {
        if (billingModel == null) return;
        billingModel.setRowCount(0);
        for (BillingRecords b : billings) {
            billingModel.addRow(new Object[]{
                b.getBillingId(), b.getReservationId(), b.getGuestName(), b.getRoomNumber(),
                b.getTotalNights(), String.format("%.2f", b.getRoomRate()),
                String.format("%.2f", b.getTotalAmount()), b.getPaymentMethod(), b.getPaymentStatus()
            });
        }
    }

    private void loadSelectedRoom() {
        int row = roomTable.getSelectedRow();
        if (row >= 0) {
            String roomNum = roomModel.getValueAt(row, 0).toString();
            for (int i = 0; i < rooms.size(); i++) {
                Room r = rooms.get(i);
                if (r.getRoomNumber().equals(roomNum)) {
                    selectedRoomIndex = i;
                    roomNumberField.setText(r.getRoomNumber());
                    categoryBox.setSelectedItem(r.getCategory());
                    priceField.setText(String.format("%.2f", r.getPrice()));
                    statusBox.setSelectedItem(r.getStatus());
                    return;
                }
            }
        }
    }

    private Room findRoom(String number) {
        for (Room r : rooms) {
            if (r.getRoomNumber().equalsIgnoreCase(number)) return r;
        }
        return null;
    }

    private void clearRoomForm() {
        roomNumberField.setText("");
        categoryBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        priceField.setText(String.format("%.2f", defaultPrices[0]));
        selectedRoomIndex = -1;
        if (roomTable != null) roomTable.clearSelection();
    }

    private void clearGuestForm() {
        guestIdField.setText("");
        guestNameField.setText("");
        guestContactField.setText("");
        guestEmailField.setText("");
        guestAddressField.setText("");
    }

    private void updateDashboard() {
        int avail = 0, occ = 0, maint = 0;
        for (Room r : rooms) {
            switch (r.getStatus()) {
                case "Available": avail++; break;
                case "Occupied": occ++; break;
                case "Maintenance": maint++; break;
                default: break;
            }
        }
        totalLabel.setText("Total Rooms: " + rooms.size());
        availableLabel.setText("Available: " + avail);
        occupiedLabel.setText("Occupied: " + occ);
        maintenanceLabel.setText("Maintenance: " + maint);
    }

    private void showHistory() {
        JTextArea area = new JTextArea(18, 60);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        if (history.isEmpty()) {
            area.setText("No activity recorded yet.");
        } else {
            for (String item : history) area.append(item + "\n");
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Room Activity History", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Hotel_Room_Report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try (FileWriter fw = new FileWriter(file)) {
                fw.write("Room Number,Category,Price,Status\n");
                for (Room r : rooms) {
                    fw.write(csv(r.getRoomNumber()) + "," + csv(r.getCategory()) + "," + r.getPrice() + "," + csv(r.getStatus()) + "\n");
                }
                recordDashboardEvent("Exported report to " + file.getName());
                JOptionPane.showMessageDialog(this, "Report exported successfully!");
            } catch (IOException ex) {
                showError("Unable to export report: " + ex.getMessage());
            }
        }
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "System Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new HotelSystem().setVisible(true);
        });
    }
}