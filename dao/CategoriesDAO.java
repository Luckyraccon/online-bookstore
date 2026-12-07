package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Categories;

public class CategoriesDAO {

    // 1. Get all categories

    public List<Categories> getAllCategories()
            throws SQLException {

        List<Categories> categories = new ArrayList<>();

        String sql = "SELECT * FROM Categories ORDER BY CategoryName";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                categories.add(mapRow(rs));
            }
        }

        return categories;
    }


    // 2. Get category by CategoryID (null if not found)

    public Categories getCategoryByID(int categoryID)
            throws SQLException {

        String sql = "SELECT * FROM Categories WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Add a new category (returns the new CategoryID)

    public int addCategory(Categories category)
            throws SQLException {

        String sql = "INSERT INTO Categories (CategoryName) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, category.getCategoryName());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    category.setCategoryID(rs.getInt(1));
                    return category.getCategoryID();
                }
            }
        }

        throw new SQLException("Failed to get generated CategoryID.");
    }


    // 4. Rename a category

    public boolean updateCategory(Categories category)
            throws SQLException {

        String sql = "UPDATE Categories SET CategoryName = ? " +
                     "WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category.getCategoryName());
            pstmt.setInt(2, category.getCategoryID());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 5. Delete a category
    // Fails with SQLException if books still use the category

    public boolean deleteCategory(int categoryID)
            throws SQLException {

        String sql = "DELETE FROM Categories WHERE CategoryID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method

    private Categories mapRow(ResultSet rs)
            throws SQLException {

        return new Categories(
            rs.getInt("CategoryID"),
            rs.getString("CategoryName")
        );
    }
}
