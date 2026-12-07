package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.CartItems;

public class CartItemsDAO {

    // 1. Get all items in a cart

    public List<CartItems> getCartItems(int cartID)
            throws SQLException {

        List<CartItems> items = new ArrayList<>();

        String sql = "SELECT * FROM CartItems WHERE CartID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }

        return items;
    }


    // 2. Get a specific item in a cart

    public CartItems getCartItem(int cartID, int bookID)
            throws SQLException {

        String sql = "SELECT * FROM CartItems " +
                     "WHERE CartID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);
            pstmt.setInt(2, bookID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Add an item to a cart

    public boolean addCartItem(CartItems item)
            throws SQLException {

        if (item.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        String sql = "INSERT INTO CartItems " +
                     "(CartID, BookID, Quantity) " +
                     "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, item.getCartID());
            pstmt.setInt(2, item.getBookID());
            pstmt.setInt(3, item.getQuantity());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 4. Update item quantity

    public boolean updateQuantity(int cartID, int bookID,
                                  int quantity)
            throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        String sql = "UPDATE CartItems SET Quantity = ? " +
                     "WHERE CartID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantity);
            pstmt.setInt(2, cartID);
            pstmt.setInt(3, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 5. Remove a specific item

    public boolean removeCartItem(int cartID, int bookID)
            throws SQLException {

        String sql = "DELETE FROM CartItems " +
                     "WHERE CartID = ? AND BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);
            pstmt.setInt(2, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Clear all items in a cart

    public boolean clearCart(int cartID)
            throws SQLException {

        String sql = "DELETE FROM CartItems WHERE CartID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, cartID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method

    private CartItems mapRow(ResultSet rs)
            throws SQLException {

        return new CartItems(
            rs.getInt("CartID"),
            rs.getInt("BookID"),
            rs.getInt("Quantity")
        );
    }
}