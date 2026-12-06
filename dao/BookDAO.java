package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;
import model.Book;

public class BookDAO {

    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM Books";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Book book = new Book(
                    rs.getInt("BookID"),
                    rs.getString("Title"),
                    rs.getString("ISBN"),
                    rs.getBigDecimal("Price"),
                    rs.getInt("StockQuantity"),
                    rs.getInt("CategoryID"),
                    rs.getInt("AdminID")
                );

                books.add(book);
            }
        }

        return books;
    }

    public Book getBookByID(int bookID) throws SQLException {

        String sql = "SELECT * FROM Books WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    return new Book(
                        rs.getInt("BookID"),
                        rs.getString("Title"),
                        rs.getString("ISBN"),
                        rs.getBigDecimal("Price"),
                        rs.getInt("StockQuantity"),
                        rs.getInt("CategoryID"),
                        rs.getInt("AdminID")
                    );
                }
            }
        }

        return null;
    }

    public List<Book> searchBooks(String keyword) throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM Books WHERE Title LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    Book book = new Book(
                        rs.getInt("BookID"),
                        rs.getString("Title"),
                        rs.getString("ISBN"),
                        rs.getBigDecimal("Price"),
                        rs.getInt("StockQuantity"),
                        rs.getInt("CategoryID"),
                        rs.getInt("AdminID")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }


    public boolean addBook(Book book) throws SQLException {

        String sql = "INSERT INTO Books " +
                    "(Title, ISBN, Price, StockQuantity, CategoryID, AdminID) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getIsbn());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setInt(4, book.getStockQuantity());
            pstmt.setInt(5, book.getCategoryID());
            pstmt.setInt(6, book.getAdminID());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateBook(Book book) throws SQLException {

        String sql = "UPDATE Books SET " +
                    "Title = ?, ISBN = ?, Price = ?, " +
                    "StockQuantity = ?, CategoryID = ?, AdminID = ? " +
                    "WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getIsbn());
            pstmt.setBigDecimal(3, book.getPrice());
            pstmt.setInt(4, book.getStockQuantity());
            pstmt.setInt(5, book.getCategoryID());
            pstmt.setInt(6, book.getAdminID());
            pstmt.setInt(7, book.getBookID());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean updateStock(int bookID, int stockQuantity)
        throws SQLException {

        String sql = "UPDATE Books SET StockQuantity = ? WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, stockQuantity);
            pstmt.setInt(2, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteBook(int bookID) throws SQLException {

        String sql = "DELETE FROM Books WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookID);

            return pstmt.executeUpdate() > 0;
        }
    }






}