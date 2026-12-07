package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Orders;

public class OrdersDAO {

    // 1. Get all orders

    public List<Orders> getAllOrders() throws SQLException {

        List<Orders> orders = new ArrayList<>();

        String sql = "SELECT * FROM Orders";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                orders.add(mapRow(rs));
            }
        }

        return orders;
    }


    // 2. Get order by OrderID

    public Orders getOrderByID(int orderID)
            throws SQLException {

        String sql = "SELECT * FROM Orders WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Get all orders belonging to a customer

    public List<Orders> getOrdersByCustomerID(int customerID)
            throws SQLException {

        List<Orders> orders = new ArrayList<>();

        String sql = "SELECT * FROM Orders WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        }

        return orders;
    }


    // 4. Create a new order

    public int createOrder(int customerID, String orderStatus)
            throws SQLException {

        String sql = "INSERT INTO Orders " +
                     "(CustomerID, OrderDate, OrderStatus) " +
                     "VALUES (?, NOW(), ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, customerID);
            pstmt.setString(2, orderStatus);

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to get generated OrderID.");
    }


    // 5. Update order status

    public boolean updateOrderStatus(int orderID,
                                     String orderStatus)
            throws SQLException {

        String sql = "UPDATE Orders SET OrderStatus = ? " +
                     "WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, orderStatus);
            pstmt.setInt(2, orderID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Delete an order

    public boolean deleteOrder(int orderID)
            throws SQLException {

        String sql = "DELETE FROM Orders WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method

    private Orders mapRow(ResultSet rs)
            throws SQLException {

        return new Orders(
            rs.getInt("OrderID"),
            rs.getInt("CustomerID"),
            rs.getTimestamp("OrderDate").toLocalDateTime(),
            rs.getString("OrderStatus")
        );
    }
}