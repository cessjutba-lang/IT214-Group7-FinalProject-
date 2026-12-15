import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;


public class Main extends JFrame {
    private final String DB_URL = "jdbc:mysql://localhost:3306/hotels_db";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "";
    private final ArrayList<Room> rooms = new ArrayList<>();
    private final ArrayList<String> history = new ArrayList<>();
    private JTable table;
    private DefaultTableModel model;
    private JTextField roomNumberField;
    private JComboBox<String> priceBox;
    private JTextField searchField;
    private JComboBox<String> categoryBox;
    private JComboBox<String> statusBox;
    private JComboBox<String> filterBox;
    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel maintenanceLabel;
    private int selectedIndex = -1;
    private boolean syncingPriceAndCategory = false;

    private final String[] categories = {
        "Single", "Double", "Deluxe", "Family", "Suite"
    };
    private final String[] priceOptions = {
        "1000.00", "1500.00", "2500.00", "3500.00", "5000.00"
    };
    private final String[] statuses = {
        "Available", "Occupied", "Maintenance"
    };

    private final Color NAVY = new Color(25, 45, 75);
    private final Color BACKGROUND = new Color(245, 247, 250);
    private final Color BLUE = new Color(45, 105, 170);
    private final Color GREEN = new Color(35, 145, 95);
    private final Color RED = new Color(195, 65, 65);
    private final Color ORANGE = new Color(220, 155, 45);

    public Main() {
        this.setTitle("Grand Hotel Management System");
        this.setSize(1200, 700);
        this.setMinimumSize(new Dimension(950, 600));
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.showLogin();
    }

    private void showLogin() {
        JPanel loginBg = new JPanel(new GridBagLayout());
        loginBg.setBackground(this.NAVY);
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(Color.WHITE);
        loginCard.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        loginCard.setPreferredSize(new Dimension(380, 430));

        JLabel titleLabel = new JLabel("HOTEL");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 35));
        titleLabel.setForeground(this.NAVY);
        titleLabel.setAlignmentX(0.5F);

        JLabel subtitleLabel = new JLabel("ROOM MANAGEMENT SYSTEM");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setAlignmentX(0.5F);

        JLabel userLabel = new JLabel("Username");
        userLabel.setAlignmentX(0.0F);
        JTextField userField = new JTextField();
        userField.setMaximumSize(new Dimension(300, 40));
        userField.setAlignmentX(0.0F);

        JLabel passLabel = new JLabel("Password");
        passLabel.setAlignmentX(0.0F);
        JPasswordField passField = new JPasswordField();
        passField.setMaximumSize(new Dimension(300, 40));
        passField.setAlignmentX(0.0F);

        JButton loginButton = this.createActionButton("LOGIN", this.BLUE);
        loginButton.setMaximumSize(new Dimension(300, 42));
        loginButton.setAlignmentX(0.5F);

        JLabel hintLabel = new JLabel("Default: admin / admin123");
        hintLabel.setForeground(Color.GRAY);
        hintLabel.setAlignmentX(0.5F);

        loginCard.add(titleLabel);
        loginCard.add(Box.createVerticalStrut(5));
        loginCard.add(subtitleLabel);
        loginCard.add(Box.createVerticalStrut(35));
        loginCard.add(userLabel);
        loginCard.add(Box.createVerticalStrut(7));
        loginCard.add(userField);
        loginCard.add(Box.createVerticalStrut(15));
        loginCard.add(passLabel);
        loginCard.add(Box.createVerticalStrut(7));
        loginCard.add(passField);
        loginCard.add(Box.createVerticalStrut(25));
        loginCard.add(loginButton);
        loginCard.add(Box.createVerticalStrut(20));
        loginCard.add(hintLabel);

        loginButton.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            if (username.equals("admin") && password.equals("admin123")) {
                passField.setText("");
                this.showDashboard();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password!",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
        passField.addActionListener(e -> loginButton.doClick());

        loginBg.add(loginCard);
        this.setContentPane(loginBg);
        this.revalidate();
        this.repaint();
    }

    private void showDashboard() {
        this.loadRoomsFromDatabase();
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(this.BACKGROUND);

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(this.NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(25, 15, 20, 15));

        JLabel brandLabel = new JLabel("GRAND HOTEL");
        brandLabel.setFont(new Font("Arial", Font.BOLD, 23));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(0.5F);

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setForeground(Color.LIGHT_GRAY);
        menuLabel.setAlignmentX(0.0F);

        sidebar.add(brandLabel);
        sidebar.add(Box.createVerticalStrut(40));
        sidebar.add(menuLabel);
        sidebar.add(Box.createVerticalStrut(20));

        JButton dashboardBtn = this.createMenuButton("Dashboard");
        JButton roomMgmtBtn = this.createMenuButton("Room Management");
        JButton historyBtn = this.createMenuButton("Activity History");
        JButton reportBtn = this.createMenuButton("Generate Report");
        JButton logoutBtn = this.createMenuButton("Logout");

        sidebar.add(dashboardBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(roomMgmtBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(historyBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(reportBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel pageTitle = new JLabel("Room Management Dashboard");
        pageTitle.setFont(new Font("Arial", Font.BOLD, 24));
        pageTitle.setForeground(this.NAVY);

        JLabel adminLabel = new JLabel("Administrator");
        adminLabel.setFont(new Font("Arial", Font.BOLD, 14));

        topBar.add(pageTitle, BorderLayout.WEST);
        topBar.add(adminLabel, BorderLayout.EAST);

        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 12, 12));
        statsPanel.setBackground(this.BACKGROUND);

        this.totalLabel = new JLabel("Total Rooms: 0");
        this.availableLabel = new JLabel("Available: 0");
        this.occupiedLabel = new JLabel("Occupied: 0");
        this.maintenanceLabel = new JLabel("Maintenance: 0");

        statsPanel.add(this.createCard(this.totalLabel, this.BLUE));
        statsPanel.add(this.createCard(this.availableLabel, this.GREEN));
        statsPanel.add(this.createCard(this.occupiedLabel, this.ORANGE));
        statsPanel.add(this.createCard(this.maintenanceLabel, this.RED));

        this.model = new DefaultTableModel(
            new String[]{"Room Number", "Category", "Price (PHP)", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        this.table = new JTable(this.model);
        this.table.setRowHeight(32);
        this.table.setFont(new Font("Arial", Font.PLAIN, 13));
        this.table.setSelectionMode(0);
        this.table.setSelectionBackground(new Color(210, 225, 245));
        this.table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        this.table.getTableHeader().setBackground(this.NAVY);
        this.table.getTableHeader().setForeground(Color.WHITE);
        this.table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        this.table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                this.loadSelectedRoom();
            }
        });

        JScrollPane tableScroll = new JScrollPane(this.table);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("Room Information"));
        formPanel.setPreferredSize(new Dimension(340, 0));

        this.roomNumberField = new JTextField();
        this.categoryBox = new JComboBox<>(this.categories);
        this.priceBox = new JComboBox<>(this.priceOptions);
        this.statusBox = new JComboBox<>(this.statuses);

        this.categoryBox.addActionListener(e -> this.syncPriceWithCategory());

        formPanel.add(new JLabel("Room Number:"));
        formPanel.add(this.roomNumberField);
        formPanel.add(new JLabel("Room Category:"));
        formPanel.add(this.categoryBox);
        formPanel.add(new JLabel("Room Price (PHP):"));
        formPanel.add(this.priceBox);
        formPanel.add(new JLabel("Room Status:"));
        formPanel.add(this.statusBox);

        JButton addBtn = this.createActionButton("Add Room", this.GREEN);
        JButton updateBtn = this.createActionButton("Update", this.BLUE);
        JButton deleteBtn = this.createActionButton("Delete", this.RED);
        JButton clearBtn = this.createActionButton("Clear", Color.GRAY);

        formPanel.add(addBtn);
        formPanel.add(updateBtn);
        formPanel.add(deleteBtn);
        formPanel.add(clearBtn);

        addBtn.addActionListener(e -> this.addRoom());
        updateBtn.addActionListener(e -> this.updateRoom());
        deleteBtn.addActionListener(e -> this.deleteRoom());
        clearBtn.addActionListener(e -> this.clearForm());

        this.searchField = new JTextField(15);
        this.filterBox = new JComboBox<>(new String[]{
            "All Rooms", "Single", "Double", "Deluxe", "Family",
            "Suite", "Available", "Occupied", "Maintenance"
        });

        JButton searchBtn = this.createActionButton("Search", this.BLUE);
        JButton refreshBtn = this.createActionButton("Refresh", Color.GRAY);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.setBackground(Color.WHITE);
        filterBar.add(new JLabel("Search Room:"));
        filterBar.add(this.searchField);
        filterBar.add(searchBtn);
        filterBar.add(new JLabel("Filter:"));
        filterBar.add(this.filterBox);
        filterBar.add(refreshBtn);

        searchBtn.addActionListener(e -> this.displayRooms());
        this.searchField.addActionListener(e -> this.displayRooms());
        this.filterBox.addActionListener(e -> this.displayRooms());
        refreshBtn.addActionListener(e -> {
            this.searchField.setText("");
            this.filterBox.setSelectedIndex(0);
            this.displayRooms();
            this.clearForm();
        });

        JPanel centerContent = new JPanel(new BorderLayout(12, 12));
        centerContent.setBackground(this.BACKGROUND);
        centerContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centerContent.add(statsPanel, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout(5, 8));
        tableContainer.setBackground(Color.WHITE);
        tableContainer.add(filterBar, BorderLayout.NORTH);
        tableContainer.add(tableScroll, BorderLayout.CENTER);

        centerContent.add(tableContainer, BorderLayout.CENTER);
        centerContent.add(formPanel, BorderLayout.EAST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(centerContent, BorderLayout.CENTER);

        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        dashboardBtn.addActionListener(e -> {
            this.updateDashboard();
            this.displayRooms();
        });
        roomMgmtBtn.addActionListener(e ->
            JOptionPane.showMessageDialog(
                this,
                "Room Management is currently displayed."
            )
        );
        historyBtn.addActionListener(e -> this.showHistory());
        reportBtn.addActionListener(e -> this.exportReport());
        logoutBtn.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );
            if (answer == JOptionPane.YES_OPTION) {
                this.selectedIndex = -1;
                this.showLogin();
            }
        });

        this.syncPriceWithCategory();
        this.setContentPane(mainPanel);
        this.displayRooms();
        this.updateDashboard();
        this.revalidate();
        this.repaint();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void loadRoomsFromDatabase() {
        this.rooms.clear();
        String sql = "SELECT room_number, room_type, rate, status FROM rooms ORDER BY room_id";

        try (Connection conn = this.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                String status = rs.getString("status");
                if (status != null && !status.isEmpty()) {
                    status = status.substring(0, 1).toUpperCase()
                        + status.substring(1).toLowerCase();
                }

                Room room = new Room(
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    rs.getDouble("rate"),
                    status
                );
                this.rooms.add(room);
            }
        } catch (SQLException e) {
            this.showError("Unable to load rooms from MySQL: " + e.getMessage());
        }
    }

    private void syncPriceWithCategory() {
        if (this.syncingPriceAndCategory || this.priceBox == null || this.categoryBox == null) {
            return;
        }
        int index = this.categoryBox.getSelectedIndex();
        if (index >= 0 && index < this.priceOptions.length) {
            this.syncingPriceAndCategory = true;
            this.priceBox.setSelectedIndex(index);
            this.syncingPriceAndCategory = false;
        }
    }

    private void selectPriceOption(double price) {
        if (this.priceBox == null) {
            return;
        }
        String formatted = String.format("%.2f", price);
        this.syncingPriceAndCategory = true;
        boolean matched = false;
        for (int i = 0; i < this.priceOptions.length; i++) {
            if (this.priceOptions[i].equals(formatted)) {
                this.priceBox.setSelectedIndex(i);
                matched = true;
                break;
            }
        }
        if (!matched) {
            this.priceBox.addItem(formatted);
            this.priceBox.setSelectedItem(formatted);
        }
        this.syncingPriceAndCategory = false;
    }

    private double getSelectedPrice() {
        Object selected = this.priceBox != null ? this.priceBox.getSelectedItem() : null;
        if (selected != null) {
            try {
                return Double.parseDouble(selected.toString().trim());
            } catch (NumberFormatException ignored) {
                // Fall back to first fixed price option
            }
        }
        return Double.parseDouble(this.priceOptions[0]);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(190, 45));
        button.setAlignmentX(0.0F);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(38, 65, 100));
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        return button;
    }

    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 35));
        return button;
    }

    private JPanel createCard(JLabel label, Color color) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 8, 20, 8));
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setHorizontalAlignment(JLabel.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void addRoom() {
        String roomNumber = this.roomNumberField.getText().trim();
        String category = (String) this.categoryBox.getSelectedItem();
        String status = (String) this.statusBox.getSelectedItem();

        if (roomNumber.isEmpty()) {
            this.showError("Please enter the room number.");
            return;
        }

        if (this.findRoom(roomNumber) != null) {
            this.showError("Room number already exists.");
            return;
        }

        String sql = "INSERT INTO rooms (room_number, room_type, rate, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = this.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, roomNumber);
            pst.setString(2, category);
            pst.setDouble(3, this.getSelectedPrice());
            pst.setString(4, status.toUpperCase());
            pst.executeUpdate();

            this.addHistory("Added: " + roomNumber + " | " + category);
            this.loadRoomsFromDatabase();
            this.displayRooms();
            this.updateDashboard();
            this.clearForm();
            JOptionPane.showMessageDialog(this, "Room added successfully!");

        } catch (SQLException e) {
            this.showError("Unable to add room: " + e.getMessage());
        }
    }

    private void updateRoom() {
        if (this.selectedIndex < 0 || this.selectedIndex >= this.rooms.size()) {
            this.showError("Please select a room from the table.");
            return;
        }

        String roomNumber = this.roomNumberField.getText().trim();
        if (roomNumber.isEmpty()) {
            this.showError("Please enter the room number.");
            return;
        }

        Room room = this.rooms.get(this.selectedIndex);
        String oldRoomNumber = room.getRoomNumber();
        Room existingRoom = this.findRoom(roomNumber);

        if (existingRoom != null && existingRoom != room) {
            this.showError("Another room already uses that room number.");
            return;
        }

        String sql = "UPDATE rooms SET room_number=?, room_type=?, rate=?, status=? WHERE room_number=?";

        try (Connection conn = this.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, roomNumber);
            pst.setString(2, (String) this.categoryBox.getSelectedItem());
            pst.setDouble(3, this.getSelectedPrice());
            pst.setString(4, ((String) this.statusBox.getSelectedItem()).toUpperCase());
            pst.setString(5, oldRoomNumber);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                this.addHistory("Updated: " + oldRoomNumber + " -> " + roomNumber);
                this.loadRoomsFromDatabase();
                this.displayRooms();
                this.updateDashboard();
                this.clearForm();
                JOptionPane.showMessageDialog(this, "Room updated successfully!");
            } else {
                this.showError("Room not found in database.");
            }
        } catch (SQLException e) {
            this.showError("Unable to update room: " + e.getMessage());
        }
    }

    private void deleteRoom() {
        if (this.selectedIndex < 0 || this.selectedIndex >= this.rooms.size()) {
            this.showError("Please select a room to delete.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this room?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            String roomNumber = this.rooms.get(this.selectedIndex).getRoomNumber();
            String sql = "DELETE FROM rooms WHERE room_number=?";

            try (Connection conn = this.getConnection();
                 PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, roomNumber);
                int rows = pst.executeUpdate();

                if (rows > 0) {
                    this.addHistory("Deleted: " + roomNumber);
                    this.loadRoomsFromDatabase();
                    this.displayRooms();
                    this.updateDashboard();
                    this.clearForm();
                    JOptionPane.showMessageDialog(this, "Room deleted successfully!");
                } else {
                    this.showError("Room not found in database.");
                }
            } catch (SQLException e) {
                this.showError("Unable to delete room. It may be linked to an existing reservation. " + e.getMessage());
            }
        }
    }

    private void displayRooms() {
        if (this.model != null) {
            this.model.setRowCount(0);
            String search = this.searchField.getText().trim().toLowerCase();
            String filter = (String) this.filterBox.getSelectedItem();
            for (Room room : this.rooms) {
                boolean matchesSearch =
                    search.isEmpty()
                    || room.getRoomNumber().toLowerCase().contains(search);
                boolean matchesFilter =
                    filter.equals("All Rooms")
                    || room.getCategory().equals(filter)
                    || room.getStatus().equals(filter);
                if (matchesSearch && matchesFilter) {
                    this.model.addRow(new Object[]{
                        room.getRoomNumber(),
                        room.getCategory(),
                        String.format("%.2f", room.getPrice()),
                        room.getStatus()
                    });
                }
            }
            this.selectedIndex = -1;
        }
    }

    private void loadSelectedRoom() {
        int row = this.table.getSelectedRow();
        if (row >= 0) {
            String roomNumber = this.model.getValueAt(row, 0).toString();
            for (int i = 0; i < this.rooms.size(); i++) {
                Room room = this.rooms.get(i);
                if (room.getRoomNumber().equals(roomNumber)) {
                    this.selectedIndex = i;
                    this.roomNumberField.setText(room.getRoomNumber());

                    this.syncingPriceAndCategory = true;
                    this.categoryBox.setSelectedItem(room.getCategory());
                    this.syncingPriceAndCategory = false;

                    this.selectPriceOption(room.getPrice());
                    this.statusBox.setSelectedItem(room.getStatus());
                    return;
                }
            }
        }
    }

    private Room findRoom(String roomNumber) {
        for (Room room : this.rooms) {
            if (room.getRoomNumber().equalsIgnoreCase(roomNumber)) {
                return room;
            }
        }
        return null;
    }

    private void clearForm() {
        this.roomNumberField.setText("");
        this.syncingPriceAndCategory = true;
        this.categoryBox.setSelectedIndex(0);
        this.priceBox.setSelectedIndex(0);
        this.statusBox.setSelectedIndex(0);
        this.syncingPriceAndCategory = false;
        this.selectedIndex = -1;
        if (this.table != null) {
            this.table.clearSelection();
        }
    }

    private void updateDashboard() {
        int available = 0;
        int occupied = 0;
        int maintenance = 0;
        for (Room room : this.rooms) {
            switch (room.getStatus() == null ? "" : room.getStatus().toLowerCase()) {
                case "available":
                    available++;
                    break;
                case "occupied":
                    occupied++;
                    break;
                case "maintenance":
                    maintenance++;
                    break;
            }
        }
        this.totalLabel.setText("Total Rooms: " + this.rooms.size());
        this.availableLabel.setText("Available: " + available);
        this.occupiedLabel.setText("Occupied: " + occupied);
        this.maintenanceLabel.setText("Maintenance: " + maintenance);
    }

    private void addHistory(String action) {
        String date = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
        this.history.add(date + " | " + action);
    }

    private void showHistory() {
        JTextArea area = new JTextArea(18, 55);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        if (this.history.isEmpty()) {
            area.setText("No activity recorded yet.");
        } else {
            for (String record : this.history) {
                area.append(record + "\n");
            }
        }
        JOptionPane.showMessageDialog(
            this,
            new JScrollPane(area),
            "Room Activity History",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Hotel_Room_Report.csv"));
        int answer = chooser.showSaveDialog(this);
        if (answer == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            try (FileWriter writer = new FileWriter(file)) {
                writer.write("Room Number,Category,Price,Status\n");
                for (Room room : this.rooms) {
                    writer.write(
                        this.csv(room.getRoomNumber()) + ","
                        + this.csv(room.getCategory()) + ","
                        + room.getPrice() + ","
                        + this.csv(room.getStatus()) + "\n"
                    );
                }
                JOptionPane.showMessageDialog(
                    this,
                    "Report exported successfully!"
                );
            } catch (IOException e) {
                this.showError("Unable to export report: " + e.getMessage());
            }
        }
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this,
            message,
            "System Error",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
            new Main().setVisible(true);
        });
    }
}