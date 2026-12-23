package com.utility;

import com.exception.InvalidInputException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    static Connection con;

    public static Connection dbConnect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            IO.println("Driver issue: " + e.getMessage());
            return null;
        }

        try {
            String url = ConfigUtil.get("db.url", "DB_URL");
            String username = ConfigUtil.get("db.username", "DB_USERNAME");
            String password = ConfigUtil.get("db.password", "DB_PASSWORD");
            con = DriverManager.getConnection(url, username, password);
        } catch (Exception e) {
            IO.println("Connection issue: " + e.getMessage());
            con = null;
        }
        return con;
    }

    public static Connection requireConnection() {
        Connection connection = dbConnect();
        if (connection == null) {
            throw new InvalidInputException("Unable to connect to database.");
        }
        return connection;
    }

    public static void dbClose() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            IO.println("DB close issue: " + e.getMessage());
        }
    }
}
