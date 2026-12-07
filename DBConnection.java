import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** MySQL connection settings. Change the username and password for your PC. */
public class DBConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/student_management?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J is missing from the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
