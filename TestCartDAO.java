import dao.CartDAO;
import model.Cart;
import database.DatabaseConnection;
import java.sql.*;
import java.util.UUID;

public class TestCartDAO {

    public static void main(String[] args) {

        CartDAO cartDAO = new CartDAO();

        int testCustomerID = 0;

        try {

            // 1. Test getCartByID()

            System.out.println("Testing getCartByID:");

            Cart cart = cartDAO.getCartByID(1);

            printCart(cart);


            // 2. Test getCartByCustomerID()

            System.out.println("\nTesting getCartByCustomerID:");

            if (cart != null) {
                Cart customerCart =
                    cartDAO.getCartByCustomerID(cart.getCustomerID());

                printCart(customerCart);
            }


            // Create a temporary customer

            testCustomerID = createTestCustomer();

            System.out.println("\nTest CustomerID: " + testCustomerID);


            // 3. Test createCart()

            System.out.println("\nTesting createCart:");

            boolean created = cartDAO.createCart(testCustomerID);

            System.out.println("Cart created: " + created);

            Cart testCart =
                cartDAO.getCartByCustomerID(testCustomerID);

            printCart(testCart);


            // 4. Test deleteCart()

            System.out.println("\nTesting deleteCart:");

            if (testCart != null) {

                boolean deleted =
                    cartDAO.deleteCart(testCart.getCartID());

                System.out.println("Cart deleted: " + deleted);

                System.out.println("Cart no longer exists: " +
                    (cartDAO.getCartByID(testCart.getCartID()) == null));
            }

        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // Clean up temporary test data

            if (testCustomerID > 0) {

                try {

                    Cart remainingCart =
                        cartDAO.getCartByCustomerID(testCustomerID);

                    if (remainingCart != null) {
                        cartDAO.deleteCart(remainingCart.getCartID());
                    }

                    deleteTestCustomer(testCustomerID);

                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    // Display cart information

    private static void printCart(Cart cart) {

        if (cart == null) {
            System.out.println("Cart not found.");
            return;
        }

        System.out.println(
            cart.getCartID() + " | " +
            cart.getCustomerID() + " | " +
            cart.getCreatedDate()
        );
    }


    // Create a temporary customer for testing

    private static int createTestCustomer() throws SQLException {

        String sql = "INSERT INTO Customer (Name, Email, Password) " +
                     "VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "Test Cart Customer");

            pstmt.setString(2,
                "testcart-" + UUID.randomUUID() + "@example.com");

            pstmt.setString(3, "TestOnly123");

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to get test CustomerID.");
    }


    // Delete the temporary customer

    private static void deleteTestCustomer(int customerID)
            throws SQLException {

        String sql = "DELETE FROM Customer WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            boolean deleted = pstmt.executeUpdate() > 0;

            System.out.println("\nTest customer deleted: " + deleted);
        }
    }
}