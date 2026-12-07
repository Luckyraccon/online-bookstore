import dao.OrdersDAO;
import model.Orders;
import java.sql.SQLException;
import java.util.List;

public class TestOrdersDAO {

    public static void main(String[] args) {

        OrdersDAO ordersDAO = new OrdersDAO();

        int testOrderID = 0;

        try {

            // 1. Test getAllOrders()

            System.out.println("Testing getAllOrders:");

            List<Orders> orders = ordersDAO.getAllOrders();

            for (Orders order : orders) {
                printOrder(order);
            }

            System.out.println("Total orders: " + orders.size());


            // 2. Test getOrderByID()

            System.out.println("\nTesting getOrderByID:");

            Orders order = ordersDAO.getOrderByID(1);

            printOrder(order);


            // 3. Test getOrdersByCustomerID()

            System.out.println("\nTesting getOrdersByCustomerID:");

            List<Orders> customerOrders =
                ordersDAO.getOrdersByCustomerID(1);

            for (Orders customerOrder : customerOrders) {
                printOrder(customerOrder);
            }

            System.out.println("Customer orders: " +
                customerOrders.size());


            // 4. Test createOrder()

            System.out.println("\nTesting createOrder:");

            testOrderID = ordersDAO.createOrder(1, "Pending");

            System.out.println("Generated OrderID: " +
                testOrderID);

            printOrder(ordersDAO.getOrderByID(testOrderID));


            // 5. Test updateOrderStatus()

            System.out.println("\nTesting updateOrderStatus:");

            boolean updated = ordersDAO.updateOrderStatus(
                testOrderID, "Completed"
            );

            System.out.println("Order status updated: " + updated);

            printOrder(ordersDAO.getOrderByID(testOrderID));


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // 6. Test deleteOrder() and clean up

            if (testOrderID > 0) {

                try {

                    System.out.println("\nTesting deleteOrder:");

                    boolean deleted =
                        ordersDAO.deleteOrder(testOrderID);

                    System.out.println("Order deleted: " +
                        deleted);

                    System.out.println("Order no longer exists: " +
                        (ordersDAO.getOrderByID(testOrderID) == null));

                    System.out.println("Total orders after deletion: " +
                        ordersDAO.getAllOrders().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // Display order information

    private static void printOrder(Orders order) {

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        System.out.println(
            order.getOrderID() + " | " +
            order.getCustomerID() + " | " +
            order.getOrderDate() + " | " +
            order.getOrderStatus()
        );
    }
}