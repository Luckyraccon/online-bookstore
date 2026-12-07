package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.OrderDetails;

public class OrderDetailsDAO {

    // 1. Get all details of an order

    public List<OrderDetails> getOrderDetails(int orderID)
            throws SQLException {

        List<OrderDetails> details = new ArrayList<>();

        String sql = "SELECT * FROM OrderDetails WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    details.add(mapRow(rs));
                }
            }
        }

        return details;
    }


    // 2. Get a specific order detail

    public OrderDetails getOrderDetail(int orderID, int bookID)
            throws SQLException {

        String sql = "SELECT * FROM OrderDetails " +
                     "WHERE OrderID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);
            pstmt.setInt(2, bookID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Add an order detail

    public boolean addOrderDetail(OrderDetails detail)
            throws SQLException {

        validateDetail(detail);

        String sql = "INSERT INTO OrderDetails " +
                     "(OrderID, BookID, Quantity, UnitPrice) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, detail.getOrderID());
            pstmt.setInt(2, detail.getBookID());
            pstmt.setInt(3, detail.getQuantity());
            pstmt.setBigDecimal(4, detail.getUnitPrice());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 4. Update an order detail

    public boolean updateOrderDetail(OrderDetails detail)
            throws SQLException {

        validateDetail(detail);

        String sql = "UPDATE OrderDetails " +
                     "SET Quantity = ?, UnitPrice = ? " +
                     "WHERE OrderID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, detail.getQuantity());
            pstmt.setBigDecimal(2, detail.getUnitPrice());
            pstmt.setInt(3, detail.getOrderID());
            pstmt.setInt(4, detail.getBookID());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 5. Delete a specific order detail

    public boolean deleteOrderDetail(int orderID, int bookID)
            throws SQLException {

        String sql = "DELETE FROM OrderDetails " +
                     "WHERE OrderID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);
            pstmt.setInt(2, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Delete all details of an order

    public boolean deleteAllOrderDetails(int orderID)
            throws SQLException {

        String sql = "DELETE FROM OrderDetails WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Validate order detail

    private void validateDetail(OrderDetails detail) {

        if (detail.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        if (detail.getUnitPrice() == null ||
            detail.getUnitPrice().signum() < 0) {

            throw new IllegalArgumentException(
                "Unit price must be non-negative."
            );
        }
    }


    // Convert a database row into an OrderDetails object

    private OrderDetails mapRow(ResultSet rs)
            throws SQLException {

        return new OrderDetails(
            rs.getInt("OrderID"),
            rs.getInt("BookID"),
            rs.getInt("Quantity"),
            rs.getBigDecimal("UnitPrice")
        );
    }
}