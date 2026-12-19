import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public static boolean isConnected() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        if (isConnected()) {
            System.out.println("Connected to hotels_db!");
        } else {
            System.out.println("Failed to connect to hotels_db.");
        }
    }
}