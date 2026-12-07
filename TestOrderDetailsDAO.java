import dao.OrdersDAO;
import dao.OrderDetailsDAO;
import model.OrderDetails;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;

public class TestOrderDetailsDAO {

    public static void main(String[] args) {

        OrdersDAO ordersDAO = new OrdersDAO();
        OrderDetailsDAO detailsDAO = new OrderDetailsDAO();

        int testOrderID = 0;

        try {

            // Create a temporary order

            testOrderID = ordersDAO.createOrder(1, "Pending");

            System.out.println("Test OrderID: " + testOrderID);


            // 1. Test addOrderDetail()

            System.out.println("\nTesting addOrderDetail:");

            OrderDetails detail1 = new OrderDetails(
                testOrderID,
                1,
                2,
                new BigDecimal("14.99")
            );

            OrderDetails detail2 = new OrderDetails(
                testOrderID,
                2,
                3,
                new BigDecimal("12.99")
            );

            System.out.println("Detail 1 added: " +
                detailsDAO.addOrderDetail(detail1));

            System.out.println("Detail 2 added: " +
                detailsDAO.addOrderDetail(detail2));


            // 2. Test getOrderDetails()

            System.out.println("\nTesting getOrderDetails:");

            List<OrderDetails> details =
                detailsDAO.getOrderDetails(testOrderID);

            for (OrderDetails detail : details) {
                printDetail(detail);
            }

            System.out.println("Total details: " + details.size());


            // 3. Test getOrderDetail()

            System.out.println("\nTesting getOrderDetail:");

            printDetail(
                detailsDAO.getOrderDetail(testOrderID, 1)
            );


            // 4. Test updateOrderDetail()

            System.out.println("\nTesting updateOrderDetail:");

            detail1.setQuantity(5);
            detail1.setUnitPrice(new BigDecimal("13.99"));

            System.out.println("Detail updated: " +
                detailsDAO.updateOrderDetail(detail1));

            printDetail(
                detailsDAO.getOrderDetail(testOrderID, 1)
            );


            // 5. Test deleteOrderDetail()

            System.out.println("\nTesting deleteOrderDetail:");

            System.out.println("Detail deleted: " +
                detailsDAO.deleteOrderDetail(testOrderID, 1));

            System.out.println("Detail no longer exists: " +
                (detailsDAO.getOrderDetail(testOrderID, 1) == null));


            // 6. Test deleteAllOrderDetails()

            System.out.println("\nTesting deleteAllOrderDetails:");

            System.out.println("All details deleted: " +
                detailsDAO.deleteAllOrderDetails(testOrderID));

            System.out.println("Remaining details: " +
                detailsDAO.getOrderDetails(testOrderID).size());


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // Clean up temporary test data

            if (testOrderID > 0) {

                try {

                    detailsDAO.deleteAllOrderDetails(testOrderID);

                    System.out.println("\nTest order deleted: " +
                        ordersDAO.deleteOrder(testOrderID));

                    System.out.println("Total orders after deletion: " +
                        ordersDAO.getAllOrders().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // Display order detail

    private static void printDetail(OrderDetails detail) {

        if (detail == null) {
            System.out.println("Order detail not found.");
            return;
        }

        System.out.println(
            detail.getOrderID() + " | " +
            detail.getBookID() + " | " +
            detail.getQuantity() + " | " +
            detail.getUnitPrice()
        );
    }
}