import dao.TransactionDAO;
import database.DatabaseConnection;

import java.sql.*;
import java.util.UUID;

public class TestTransactionDAO {

    private static final TransactionDAO transactionDAO =
            new TransactionDAO();

    public static void main(String[] args) throws SQLException {

        int customerID = 0;
        int cartID = 0;
        int bookID = 0;

        try {
            customerID = createTestCustomer();
            cartID = createTestCart(customerID);
            bookID = createTestBook();

            System.out.println("Test CustomerID: " + customerID);
            System.out.println("Test CartID: " + cartID);
            System.out.println("Test BookID: " + bookID);

            // Test 1: Empty cart

            System.out.println("\nTest 1: Empty Cart");

            expectRejected(customerID);

            check("No order created",
                    getOrderCount(customerID) == 0);

            // Test 2: Insufficient stock

            System.out.println("\nTest 2: Insufficient Stock");

            addCartItem(cartID, bookID, 11);

            expectRejected(customerID);

            check("No order created",
                    getOrderCount(customerID) == 0);

            check("Stock unchanged",
                    getStock(bookID) == 10);

            check("Cart item preserved",
                    getCartQuantity(cartID, bookID) == 11);

            // Test 3: Successful checkout

            System.out.println("\nTest 3: Successful Checkout");

            updateCartQuantity(cartID, bookID, 2);

            int orderID = transactionDAO.placeOrder(customerID);

            System.out.println("OrderID: " + orderID);

            check("Order created",
                    getOrderCount(customerID) == 1);

            check("Order details created",
                    getOrderQuantity(orderID, bookID) == 2);

            check("Stock reduced to 8",
                    getStock(bookID) == 8);

            check("Cart cleared",
                    getCartQuantity(cartID, bookID) == 0);

            // Test 4: Cancel order

            System.out.println("\nTest 4: Cancel Order");

            boolean cancelled =
                    transactionDAO.cancelOrder(orderID);

            check("Order cancelled", cancelled);

            check("Stock restored to 10",
                    getStock(bookID) == 10);

            check("Order status is Cancelled",
                    getOrderStatus(orderID).equals("Cancelled"));

            // Test 5: Duplicate cancellation

            System.out.println("\nTest 5: Duplicate Cancellation");

            boolean cancelledAgain =
                    transactionDAO.cancelOrder(orderID);

            check("Duplicate cancellation rejected",
                    !cancelledAgain);

            check("Stock remains 10",
                    getStock(bookID) == 10);

            System.out.println("\nAll tests passed.");

        } finally {

            System.out.println("\nCleaning up test data...");

            cleanup(customerID, cartID, bookID);

            System.out.println("Cleanup completed.");
        }
    }

    private static int createTestCustomer() throws SQLException {

        String email = "transaction.test."
                + UUID.randomUUID()
                + "@example.com";

        String sql = "INSERT INTO Customer "
                + "(Name, Email, Password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "Transaction Test");
            pstmt.setString(2, email);
            pstmt.setString(3, "Test123456");

            pstmt.executeUpdate();

            return getGeneratedID(pstmt);
        }
    }

    private static int createTestCart(int customerID)
            throws SQLException {

        String sql = "INSERT INTO Cart "
                + "(CustomerID, CreatedDate) VALUES (?, NOW())";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, customerID);
            pstmt.executeUpdate();

            return getGeneratedID(pstmt);
        }
    }

    private static int createTestBook() throws SQLException {

        String isbn = String.valueOf(
                1000000000000L
                + java.util.concurrent.ThreadLocalRandom.current()
                    .nextLong(9000000000000L));

        String sql = "INSERT INTO Books "
                + "(Title, ISBN, Price, StockQuantity, "
                + "CategoryID, AdminID) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "Transaction Test Book");
            pstmt.setString(2, isbn);
            pstmt.setBigDecimal(3,
                    new java.math.BigDecimal("10.00"));
            pstmt.setInt(4, 10);
            pstmt.setInt(5, 1);
            pstmt.setInt(6, 1);

            pstmt.executeUpdate();

            return getGeneratedID(pstmt);
        }
    }

    private static int getGeneratedID(PreparedStatement pstmt)
            throws SQLException {

        try (ResultSet rs = pstmt.getGeneratedKeys()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

            throw new SQLException("No generated ID returned.");
        }
    }

    private static void addCartItem(
            int cartID, int bookID, int quantity)
            throws SQLException {

        executeUpdate(
                "INSERT INTO CartItems "
                + "(CartID, BookID, Quantity) VALUES (?, ?, ?)",
                cartID, bookID, quantity);
    }

    private static void updateCartQuantity(
            int cartID, int bookID, int quantity)
            throws SQLException {

        executeUpdate(
                "UPDATE CartItems SET Quantity = ? "
                + "WHERE CartID = ? AND BookID = ?",
                quantity, cartID, bookID);
    }

    private static int getOrderCount(int customerID)
            throws SQLException {

        return queryInt(
                "SELECT COUNT(*) FROM Orders WHERE CustomerID = ?",
                customerID);
    }

    private static int getStock(int bookID)
            throws SQLException {

        return queryInt(
                "SELECT StockQuantity FROM Books WHERE BookID = ?",
                bookID);
    }

    private static int getCartQuantity(int cartID, int bookID)
            throws SQLException {

        return queryInt(
                "SELECT Quantity FROM CartItems "
                + "WHERE CartID = ? AND BookID = ?",
                cartID, bookID);
    }

    private static int getOrderQuantity(int orderID, int bookID)
            throws SQLException {

        return queryInt(
                "SELECT Quantity FROM OrderDetails "
                + "WHERE OrderID = ? AND BookID = ?",
                orderID, bookID);
    }

    private static String getOrderStatus(int orderID)
            throws SQLException {

        String sql = "SELECT OrderStatus FROM Orders "
                + "WHERE OrderID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("OrderStatus");
                }

                throw new SQLException("Order not found.");
            }
        }
    }

    private static void expectRejected(int customerID)
            throws SQLException {

        try {

            transactionDAO.placeOrder(customerID);

            throw new AssertionError(
                    "Checkout should have been rejected.");

        } catch (IllegalStateException e) {

            System.out.println("Checkout rejected: "
                    + e.getMessage());
        }
    }

    private static int queryInt(String sql, int... parameters)
            throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                pstmt.setInt(i + 1, parameters[i]);
            }

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                return 0;
            }
        }
    }

    private static void executeUpdate(
            String sql, int... parameters)
            throws SQLException {

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                pstmt.setInt(i + 1, parameters[i]);
            }

            pstmt.executeUpdate();
        }
    }

    private static void check(String message, boolean result) {

        if (!result) {
            throw new AssertionError("FAIL: " + message);
        }

        System.out.println("PASS: " + message);
    }

    private static void cleanup(
            int customerID, int cartID, int bookID)
            throws SQLException {

        if (customerID > 0) {

            executeUpdate(
                    "DELETE FROM OrderDetails WHERE OrderID IN "
                    + "(SELECT OrderID FROM Orders "
                    + "WHERE CustomerID = ?)",
                    customerID);

            executeUpdate(
                    "DELETE FROM Orders WHERE CustomerID = ?",
                    customerID);
        }

        if (cartID > 0) {

            executeUpdate(
                    "DELETE FROM CartItems WHERE CartID = ?",
                    cartID);

            executeUpdate(
                    "DELETE FROM Cart WHERE CartID = ?",
                    cartID);
        }

        if (customerID > 0) {

            executeUpdate(
                    "DELETE FROM Customer WHERE CustomerID = ?",
                    customerID);
        }

        if (bookID > 0) {

            executeUpdate(
                    "DELETE FROM Books WHERE BookID = ?",
                    bookID);
        }
    }
}