package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

public class AuthRepository {

    public Role login(String username, String password) {

        try (Connection con = DBConnection.dbConnect()) {

            // Step 1: Write SQL

            String sql = "{CALL login(?,?,?)}";

            // Step 2: prepare the statement to execute the query

            CallableStatement callableStatement = con.prepareCall(sql);

            // Step 3: give values of parameters ?,?,?

            callableStatement.setString(1, username);
            callableStatement.setString(2, password);

            callableStatement.registerOutParameter(3, Types.VARCHAR);

            // Step 4: execute the query

            callableStatement.execute();

            String role = callableStatement.getString(3);

            return Role.valueOf(role);

        } catch (SQLException e) {

            e.printStackTrace();

            throw new InvalidCredentialsException("Invalid credentials");
        }
    }
}