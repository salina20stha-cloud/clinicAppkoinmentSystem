package Clinic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/clinic_db?useSSL=false&serverTimezone=UTC",
                "root",
                "@aa6y55LNsall"
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}