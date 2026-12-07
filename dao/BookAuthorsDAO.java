package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Authors;
import model.BookAuthors;

// BookAuthors links Books and Authors (many-to-many)

public class BookAuthorsDAO {

    // 1. Get all links

    public List<BookAuthors> getAllBookAuthors()
            throws SQLException {

        List<BookAuthors> links = new ArrayList<>();

        String sql = "SELECT * FROM BookAuthors ORDER BY BookID, AuthorID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                links.add(mapRow(rs));
            }
        }

        return links;
    }


    // 2. Get all authors of a book

    public List<Authors> getAuthorsByBookID(int bookID)
            throws SQLException {

        List<Authors> authors = new ArrayList<>();

        String sql = "SELECT a.AuthorID, a.AuthorName " +
                     "FROM Authors a " +
                     "JOIN BookAuthors ba ON a.AuthorID = ba.AuthorID " +
                     "WHERE ba.BookID = ? " +
                     "ORDER BY a.AuthorName";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    authors.add(new Authors(
                        rs.getInt("AuthorID"),
                        rs.getString("AuthorName")
                    ));
                }
            }
        }

        return authors;
    }


    // 3. Get the BookIDs of all books by an author

    public List<Integer> getBookIDsByAuthorID(int authorID)
            throws SQLException {

        List<Integer> bookIDs = new ArrayList<>();

        String sql = "SELECT BookID FROM BookAuthors " +
                     "WHERE AuthorID = ? ORDER BY BookID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, authorID);

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    bookIDs.add(rs.getInt("BookID"));
                }
            }
        }

        return bookIDs;
    }


    // 4. Link an author to a book
    // Fails with SQLException if the link already exists

    public boolean addBookAuthor(int bookID, int authorID)
            throws SQLException {

        String sql = "INSERT INTO BookAuthors (BookID, AuthorID) " +
                     "VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);
            pstmt.setInt(2, authorID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 5. Remove one author from a book

    public boolean removeBookAuthor(int bookID, int authorID)
            throws SQLException {

        String sql = "DELETE FROM BookAuthors " +
                     "WHERE BookID = ? AND AuthorID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);
            pstmt.setInt(2, authorID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // 6. Remove all authors from a book
    // (call this before deleting a book)

    public boolean removeAllAuthorsFromBook(int bookID)
            throws SQLException {

        String sql = "DELETE FROM BookAuthors WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }


    // Helper method

    private BookAuthors mapRow(ResultSet rs)
            throws SQLException {

        return new BookAuthors(
            rs.getInt("BookID"),
            rs.getInt("AuthorID")
        );
    }
}
