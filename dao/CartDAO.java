package dao;

import java.sql.*;
import database.DatabaseConnection;
import model.Cart;

public class CartDAO {

    // 1. Get cart by CartID

    public Cart getCartByID(int cartID) throws SQLException {

        String sql = "SELECT * FROM Cart WHERE CartID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 2. Get cart by CustomerID

    public Cart getCartByCustomerID(int customerID)
            throws SQLException {

        String sql = "SELECT * FROM Cart WHERE CustomerID = ?";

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


    // 3. Create a new cart

    public boolean createCart(int customerID)
            throws SQLException {

        String sql = "INSERT INTO Cart (CustomerID, CreatedDate) " +
                     "VALUES (?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 4. Delete a cart

    public boolean deleteCart(int cartID) throws SQLException {

        String sql = "DELETE FROM Cart WHERE CartID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method: convert a database row into a Cart object

    private Cart mapRow(ResultSet rs) throws SQLException {

        return new Cart(
            rs.getInt("CartID"),
            rs.getInt("CustomerID"),
            rs.getTimestamp("CreatedDate").toLocalDateTime()
        );
    }
}