//package hello;
//
//import java.sql.Connection;
//import java.sql.DriverManager;
//import java.sql.SQLException;
//
//public class DBHelper {
//    private static final String URL = "jdbc:mysql://localhost:3306/libdb";
//    private static final String USER = "root";
//    private static final String PASS = "msipc2004";
//
//
//public static Connection getConnection() throws SQLException {
//    return DriverManager.getConnection(URL, USER, PASS);
//}
//}
package hello;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/libdb";
    private static final String USER = "root";
    private static final String PASS = "msipc2004";

    public static Connection getConnection() throws SQLException {
        try {
            // ✅ Add this line — it loads the MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("? MySQL JDBC Driver not found.");
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // ✅ Admin validation method
    public static boolean validateAdmin(String username, String password) {
        String query = "SELECT * FROM admin WHERE username=? AND password=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error validating admin: " + e.getMessage());
            return false;
        }
    }
}
