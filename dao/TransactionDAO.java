package dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import database.DatabaseConnection;
import model.Book;
import model.Customer;

public class TransactionDAO {

    public int registerCustomer(Customer customer) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int customerID;
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Customer (Name, Email, Password) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, customer.getName());
                    pstmt.setString(2, customer.getEmail());
                    pstmt.setString(3, customer.getPassword());
                    pstmt.executeUpdate();
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        rs.next();
                        customerID = rs.getInt(1);
                    }
                }
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Cart (CustomerID, CreatedDate) VALUES (?, NOW())")) {
                    pstmt.setInt(1, customerID);
                    pstmt.executeUpdate();
                }
                conn.commit();
                customer.setCustomerID(customerID);
                return customerID;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean deleteCustomer(int customerID) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (count(conn, "SELECT COUNT(*) FROM Orders WHERE CustomerID = ?", customerID) > 0) {
                return false;
            }
            conn.setAutoCommit(false);
            try {
                run(conn, "DELETE FROM CartItems WHERE CartID IN (SELECT CartID FROM Cart WHERE CustomerID = ?)", customerID);
                run(conn, "DELETE FROM Cart WHERE CustomerID = ?", customerID);
                run(conn, "DELETE FROM Customer WHERE CustomerID = ?", customerID);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public int addBook(Book book, List<Integer> authorIDs) throws SQLException {

        String sql = "INSERT INTO Books (Title, ISBN, Price, StockQuantity, CategoryID, AdminID) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int bookID;
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, book.getTitle());
                    pstmt.setString(2, book.getIsbn());
                    pstmt.setBigDecimal(3, book.getPrice());
                    pstmt.setInt(4, book.getStockQuantity());
                    pstmt.setInt(5, book.getCategoryID());
                    pstmt.setInt(6, book.getAdminID());
                    pstmt.executeUpdate();
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        rs.next();
                        bookID = rs.getInt(1);
                    }
                }
                linkAuthors(conn, bookID, authorIDs);
                conn.commit();
                return bookID;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateBook(Book book, List<Integer> authorIDs) throws SQLException {

        String sql = "UPDATE Books SET Title = ?, ISBN = ?, Price = ?, StockQuantity = ?, "
                + "CategoryID = ?, AdminID = ? WHERE BookID = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, book.getTitle());
                    pstmt.setString(2, book.getIsbn());
                    pstmt.setBigDecimal(3, book.getPrice());
                    pstmt.setInt(4, book.getStockQuantity());
                    pstmt.setInt(5, book.getCategoryID());
                    pstmt.setInt(6, book.getAdminID());
                    pstmt.setInt(7, book.getBookID());
                    pstmt.executeUpdate();
                }
                run(conn, "DELETE FROM BookAuthors WHERE BookID = ?", book.getBookID());
                linkAuthors(conn, book.getBookID(), authorIDs);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean deleteBook(int bookID) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (count(conn, "SELECT COUNT(*) FROM OrderDetails WHERE BookID = ?", bookID) > 0) {
                return false;
            }
            conn.setAutoCommit(false);
            try {
                run(conn, "DELETE FROM BookAuthors WHERE BookID = ?", bookID);
                run(conn, "DELETE FROM CartItems WHERE BookID = ?", bookID);
                run(conn, "DELETE FROM Books WHERE BookID = ?", bookID);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public int placeOrder(int customerID) throws SQLException {

        String itemsSql = "SELECT ci.BookID, ci.Quantity, b.Price, b.StockQuantity, b.Title "
                + "FROM Cart c "
                + "JOIN CartItems ci ON c.CartID = ci.CartID "
                + "JOIN Books b ON ci.BookID = b.BookID "
                + "WHERE c.CustomerID = ? FOR UPDATE";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                List<Object[]> items = new ArrayList<>();
                try (PreparedStatement pstmt = conn.prepareStatement(itemsSql)) {
                    pstmt.setInt(1, customerID);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        while (rs.next()) {
                            items.add(new Object[] {rs.getInt("BookID"), rs.getInt("Quantity"),
                                    rs.getBigDecimal("Price"), rs.getInt("StockQuantity"), rs.getString("Title")});
                        }
                    }
                }
                if (items.isEmpty()) {
                    throw new IllegalStateException("Your cart is empty.");
                }
                for (Object[] item : items) {
                    if ((int) item[1] > (int) item[3]) {
                        throw new IllegalStateException("Only " + item[3] + " left of " + item[4] + ".");
                    }
                }

                int orderID;
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO Orders (CustomerID, OrderDate, OrderStatus) VALUES (?, NOW(), 'Pending')",
                        Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, customerID);
                    pstmt.executeUpdate();
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        rs.next();
                        orderID = rs.getInt(1);
                    }
                }

                try (PreparedStatement detail = conn.prepareStatement(
                             "INSERT INTO OrderDetails (OrderID, BookID, Quantity, UnitPrice) VALUES (?, ?, ?, ?)");
                     PreparedStatement stock = conn.prepareStatement(
                             "UPDATE Books SET StockQuantity = StockQuantity - ? WHERE BookID = ?")) {
                    for (Object[] item : items) {
                        detail.setInt(1, orderID);
                        detail.setInt(2, (int) item[0]);
                        detail.setInt(3, (int) item[1]);
                        detail.setBigDecimal(4, (BigDecimal) item[2]);
                        detail.executeUpdate();
                        stock.setInt(1, (int) item[1]);
                        stock.setInt(2, (int) item[0]);
                        stock.executeUpdate();
                    }
                }

                run(conn, "DELETE FROM CartItems WHERE CartID = (SELECT CartID FROM Cart WHERE CustomerID = ?)", customerID);
                conn.commit();
                return orderID;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean cancelOrder(int orderID) throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String status;
                try (PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT OrderStatus FROM Orders WHERE OrderID = ? FOR UPDATE")) {
                    pstmt.setInt(1, orderID);
                    try (ResultSet rs = pstmt.executeQuery()) {
                        rs.next();
                        status = rs.getString(1);
                    }
                }
                if (status.equals("Cancelled")) {
                    conn.rollback();
                    return false;
                }
                run(conn, "UPDATE Books b JOIN OrderDetails od ON b.BookID = od.BookID "
                        + "SET b.StockQuantity = b.StockQuantity + od.Quantity WHERE od.OrderID = ?", orderID);
                run(conn, "UPDATE Orders SET OrderStatus = 'Cancelled' WHERE OrderID = ?", orderID);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void linkAuthors(Connection conn, int bookID, List<Integer> authorIDs) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement("INSERT INTO BookAuthors (BookID, AuthorID) VALUES (?, ?)")) {
            for (int authorID : authorIDs) {
                pstmt.setInt(1, bookID);
                pstmt.setInt(2, authorID);
                pstmt.executeUpdate();
            }
        }
    }

    private int count(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void run(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
