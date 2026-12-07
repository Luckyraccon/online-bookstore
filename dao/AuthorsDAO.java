package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Authors;

public class AuthorsDAO {

    // 1. Get all authors

    public List<Authors> getAllAuthors()
            throws SQLException {

        List<Authors> authors = new ArrayList<>();

        String sql = "SELECT * FROM Authors ORDER BY AuthorName";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                authors.add(mapRow(rs));
            }
        }

        return authors;
    }


    // 2. Get author by AuthorID (null if not found)

    public Authors getAuthorByID(int authorID)
            throws SQLException {

        String sql = "SELECT * FROM Authors WHERE AuthorID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }

        return null;
    }


    // 3. Search authors by part of their name

    public List<Authors> searchAuthorsByName(String keyword)
            throws SQLException {

        List<Authors> authors = new ArrayList<>();

        String sql = "SELECT * FROM Authors WHERE AuthorName LIKE ? " +
                     "ORDER BY AuthorName";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    authors.add(mapRow(rs));
                }
            }
        }

        return authors;
    }


    // 4. Add a new author (returns the new AuthorID)

    public int addAuthor(Authors author)
            throws SQLException {

        String sql = "INSERT INTO Authors (AuthorName) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, author.getAuthorName());

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    author.setAuthorID(rs.getInt(1));
                    return author.getAuthorID();
                }
            }
        }

        throw new SQLException("Failed to get generated AuthorID.");
    }


    // 5. Update an author's name

    public boolean updateAuthor(Authors author)
            throws SQLException {

        String sql = "UPDATE Authors SET AuthorName = ? " +
                     "WHERE AuthorID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, author.getAuthorName());
            pstmt.setInt(2, author.getAuthorID());

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Delete an author
    // Fails with SQLException if the author is still linked to books
    // (remove the BookAuthors rows first)

    public boolean deleteAuthor(int authorID)
            throws SQLException {

        String sql = "DELETE FROM Authors WHERE AuthorID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method

    private Authors mapRow(ResultSet rs)
            throws SQLException {

        return new Authors(
            rs.getInt("AuthorID"),
            rs.getString("AuthorName")
        );
    }
}
