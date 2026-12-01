
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class DatabaseManager {

    private static final String URL = "jdbc:sqlite:electricity.db";

    // Connect to SQLite database
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Create table if it does not exist
    public static void createTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS readings (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                reading_date TEXT NOT NULL,
                previous_reading REAL NOT NULL,
                current_reading REAL NOT NULL,
                units_consumed REAL NOT NULL
            )
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
            System.out.println("Database table is ready!");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Save a meter reading
    public static void saveReading(
            String date,
            double previous,
            double current,
            double units) {

        String sql = """
            INSERT INTO readings
            (reading_date, previous_reading,
             current_reading, units_consumed)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, date);
            statement.setDouble(2, previous);
            statement.setDouble(3, current);
            statement.setDouble(4, units);

            statement.executeUpdate();
            System.out.println("Reading saved successfully!");

        } catch (SQLException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    // Get all reading history
    public static String getReadingHistory() {
        StringBuilder history = new StringBuilder();

        String sql = """
            SELECT id, reading_date, previous_reading,
                   current_reading, units_consumed
            FROM readings
            ORDER BY id DESC
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {

            history.append(
                String.format("%-4s %-12s %-12s %-12s %-10s%n",
                    "ID", "Date", "Previous", "Current", "Units")
            );

            history.append(
                "----------------------------------------------------------\n"
            );

            boolean found = false;

            while (rs.next()) {
    System.out.println(
        rs.getString("month") + " : " +
        rs.getDouble("total_units")
    );
}
 {
                found = true;

                history.append(
                    String.format("%-4d %-12s %-12.2f %-12.2f %-10.2f%n",
                        rs.getInt("id"),
                        rs.getString("reading_date"),
                        rs.getDouble("previous_reading"),
                        rs.getDouble("current_reading"),
                        rs.getDouble("units_consumed")
                    )
                );
            }

            if (!found) {
                return "No readings found.";
            }

        } catch (SQLException e) {
            return "Error loading history: " + e.getMessage();
        }

        return history.toString();
    }

    // Get total units consumed for each month
    public static Map<String, Double> getMonthlyUsage() {
        Map<String, Double> monthlyUsage = new LinkedHashMap<>();

        String sql = """
            SELECT strftime('%Y-%m', reading_date) AS month,
                   SUM(units_consumed) AS total_units
            FROM readings
            GROUP BY strftime('%Y-%m', reading_date)
            ORDER BY month
            """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {


while (rs.next()) {
    String month = rs.getString(1);
    double totalUnits = rs.getDouble(2);

    System.out.println(month + " : " + totalUnits);

    monthlyUsage.put(month, totalUnits);
}

        } catch (SQLException e) {
            System.out.println(
                "Monthly usage error: " + e.getMessage()
            );
            e.printStackTrace();
        }

        return monthlyUsage;
    }
}
