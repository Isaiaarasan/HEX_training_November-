package com.utility;

import com.exception.InvalidInputException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    static Connection con;

    public static Connection dbConnect() {
        // Step 1: loading the driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // IO.println("Driver loaded...");
        } catch (ClassNotFoundException e) {
            IO.println("Driver issue " + e.getMessage());
        }

        // Step 2: Establish the connection
        try {
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/Gig_workflow",
                    "root",
                    "17652000");
            // IO.println("Connection established at loc: " + con);
        } catch (Exception e) {
            IO.println("Connection issue " + e.getMessage());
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
                // IO.println("Db Connection closed..");
            }
        } catch (SQLException e) {
            IO.println("DB close issue " + e.getMessage());
        }
    }

    void main() {
        DBConnection.dbConnect();
        DBConnection.dbClose();
    }
}
