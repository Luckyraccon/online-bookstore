package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Customer;

public class CustomerDAO {

    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM Customer ORDER BY CustomerID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                customers.add(mapRow(rs));
            }
        }

        return customers;
    }

    public Customer getCustomerByID(int customerID) throws SQLException {

        String sql = "SELECT * FROM Customer WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    public Customer login(String email, String password) throws SQLException {

        String sql = "SELECT * FROM Customer WHERE Email = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next() && rs.getString("Password").equals(password)) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }

    public int addCustomer(Customer customer) throws SQLException {

        String sql = "INSERT INTO Customer (Name, Email, Password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setString(3, customer.getPassword());
            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    customer.setCustomerID(rs.getInt(1));
                    return customer.getCustomerID();
                }
            }
        }

        throw new SQLException("Failed to get generated CustomerID.");
    }

    public boolean updateCustomer(Customer customer) throws SQLException {

        String sql = "UPDATE Customer SET Name = ?, Email = ? WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getName());
            pstmt.setString(2, customer.getEmail());
            pstmt.setInt(3, customer.getCustomerID());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteCustomer(int customerID) throws SQLException {

        String sql = "DELETE FROM Customer WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            return pstmt.executeUpdate() > 0;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {

        return new Customer(
            rs.getInt("CustomerID"),
            rs.getString("Name"),
            rs.getString("Email")
        );
    }
}
