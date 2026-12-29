package com.repository;

import com.dto.CustomerPolicyDto;
import com.enums.PolicyType;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerPolicyRepository {
    public List<CustomerPolicyDto> getAllCustomersWithPolicy() {
        List<CustomerPolicyDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS customer_id,
                       c.name AS customer_name,
                       c.city,
                       p.type AS policy_type,
                       p.premium
                       FROM Customer c
                       JOIN Policy p ON c.policy_id=p.id
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(new CustomerPolicyDto(
                        rst.getInt("customer_id"),
                        rst.getString("customer_name"),
                        rst.getString("city"),
                        PolicyType.valueOf(rst.getString("policy_type").toUpperCase()),
                        rst.getDouble("premium")
                ));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch Customers Policy: " + e.getMessage());
        }
        return list;
    }

}
