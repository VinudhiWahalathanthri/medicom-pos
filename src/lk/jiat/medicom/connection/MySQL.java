package lk.jiat.medicom.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.logging.Logger;
import java.util.logging.Level;

public class MySQL {

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/pharmacy", "root", "Vinudhi@2009");
            }
            return connection;
        } catch (SQLException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Oops Something went wrong");
        }
    }
    public static void iud(String query) {
        try {
            getConnection().createStatement().executeUpdate(query);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public static ResultSet search(String query) {
        try {
            return getConnection().createStatement().executeQuery(query);
        } catch (SQLException e) {
            Logger.getLogger(MySQL.class.getName()).log(Level.SEVERE, null, e);
            return null;
        }

    }
}
