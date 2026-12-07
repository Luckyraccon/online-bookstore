import dao.CartDAO;
import dao.CartItemsDAO;
import model.Cart;
import model.CartItems;
import database.DatabaseConnection;
import java.sql.*;
import java.util.List;
import java.util.UUID;

public class TestCartItemsDAO {

    public static void main(String[] args) {

        CartDAO cartDAO = new CartDAO();
        CartItemsDAO itemsDAO = new CartItemsDAO();

        int testCustomerID = 0;
        int testCartID = 0;

        try {

            // Create temporary customer and cart

            testCustomerID = createTestCustomer();

            cartDAO.createCart(testCustomerID);

            Cart cart =
                cartDAO.getCartByCustomerID(testCustomerID);

            if (cart == null) {
                throw new SQLException("Test cart not found.");
            }

            testCartID = cart.getCartID();

            System.out.println("Test CustomerID: " +
                testCustomerID);

            System.out.println("Test CartID: " + testCartID);


            // 1. Test addCartItem()

            System.out.println("\nTesting addCartItem:");

            CartItems item1 =
                new CartItems(testCartID, 1, 2);

            CartItems item2 =
                new CartItems(testCartID, 2, 3);

            System.out.println("Item 1 added: " +
                itemsDAO.addCartItem(item1));

            System.out.println("Item 2 added: " +
                itemsDAO.addCartItem(item2));


            // 2. Test getCartItems()

            System.out.println("\nTesting getCartItems:");

            List<CartItems> items =
                itemsDAO.getCartItems(testCartID);

            for (CartItems item : items) {
                printItem(item);
            }

            System.out.println("Total items: " + items.size());


            // 3. Test getCartItem()

            System.out.println("\nTesting getCartItem:");

            printItem(itemsDAO.getCartItem(testCartID, 1));


            // 4. Test updateQuantity()

            System.out.println("\nTesting updateQuantity:");

            boolean updated =
                itemsDAO.updateQuantity(testCartID, 1, 5);

            System.out.println("Quantity updated: " + updated);

            printItem(itemsDAO.getCartItem(testCartID, 1));


            // 5. Test removeCartItem()

            System.out.println("\nTesting removeCartItem:");

            boolean removed =
                itemsDAO.removeCartItem(testCartID, 1);

            System.out.println("Item removed: " + removed);

            System.out.println("Item no longer exists: " +
                (itemsDAO.getCartItem(testCartID, 1) == null));


            // 6. Test clearCart()

            System.out.println("\nTesting clearCart:");

            boolean cleared =
                itemsDAO.clearCart(testCartID);

            System.out.println("Cart cleared: " + cleared);

            System.out.println("Remaining items: " +
                itemsDAO.getCartItems(testCartID).size());


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // Clean up temporary test data

            try {

                if (testCustomerID > 0) {

                    Cart remainingCart =
                        cartDAO.getCartByCustomerID(
                            testCustomerID
                        );

                    if (remainingCart != null) {

                        int cartID = remainingCart.getCartID();

                        itemsDAO.clearCart(cartID);

                        System.out.println("\nTest cart deleted: " +
                            cartDAO.deleteCart(cartID));
                    }

                    deleteTestCustomer(testCustomerID);
                }

            } catch (SQLException e) {

                e.printStackTrace();
            }
        }
    }


    // Display cart item

    private static void printItem(CartItems item) {

        if (item == null) {
            System.out.println("Item not found.");
            return;
        }

        System.out.println(
            item.getCartID() + " | " +
            item.getBookID() + " | " +
            item.getQuantity()
        );
    }


    // Create temporary customer

    private static int createTestCustomer()
            throws SQLException {

        String sql = "INSERT INTO Customer " +
                     "(Name, Email, Password) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "Test CartItems Customer");

            pstmt.setString(2,
                "testitems-" + UUID.randomUUID() + "@example.com");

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


    // Delete temporary customer

    private static void deleteTestCustomer(int customerID)
            throws SQLException {

        String sql = "DELETE FROM Customer WHERE CustomerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerID);

            System.out.println("Test customer deleted: " +
                (pstmt.executeUpdate() > 0));
        }
    }
}