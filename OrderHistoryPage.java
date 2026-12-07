import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.BookDAO;
import dao.OrderDetailsDAO;
import dao.OrdersDAO;
import dao.TransactionDAO;
import model.Book;
import model.OrderDetails;
import model.Orders;

public class OrderHistoryPage extends JPanel {

    private final TitlePage app;
    private final OrdersDAO orders = new OrdersDAO();
    private final OrderDetailsDAO orderDetails = new OrderDetailsDAO();
    private final BookDAO books = new BookDAO();
    private final TransactionDAO transactions = new TransactionDAO();
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JTable orderTable = TitlePage.table("Order #", "Date", "Status", "Items", "Total");
    private final JTable detailTable = TitlePage.table("Title", "Qty", "Price", "Subtotal");
    private final JLabel detailLabel = TitlePage.label("Select an order to see what's in it.");
    private final JButton cancel = TitlePage.retroButton("Cancel Order");
    private final JLabel message = TitlePage.message();
    private List<Orders> rows = new ArrayList<>();
    private Map<Integer, Book> bookMap = new HashMap<>();

    public OrderHistoryPage(TitlePage app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Color.WHITE);

        body.setOpaque(false);
        body.add(TitlePage.signInNotice(app, "Please sign in to see your orders."), "guest");
        body.add(buildOrders(), "orders");

        JPanel content = TitlePage.pageContent("Order History");
        content.add(body, BorderLayout.CENTER);
        add(TitlePage.centered(content));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                message.setText(" ");
                if (app.isSignedIn()) {
                    cards.show(body, "orders");
                    loadOrders(-1);
                } else {
                    cards.show(body, "guest");
                }
            }
        });
    }

    private JPanel buildOrders() {
        TitlePage.widths(orderTable, 70, 190, 110, 60, 90);
        TitlePage.widths(detailTable, 330, 60, 90, 100);
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });

        JPanel details = new JPanel(new BorderLayout(0, 6));
        details.setOpaque(false);
        details.add(detailLabel, BorderLayout.NORTH);
        details.add(TitlePage.scroll(detailTable), BorderLayout.CENTER);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 10));
        tables.setOpaque(false);
        tables.add(TitlePage.scroll(orderTable));
        tables.add(details);

        cancel.addActionListener(e -> cancelOrder());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bottom.setOpaque(false);
        bottom.add(cancel);
        bottom.add(message);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.add(tables, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadOrders(int selectId) {
        try {
            bookMap = new HashMap<>();
            for (Book book : books.getAllBooks()) {
                bookMap.put(book.getBookID(), book);
            }
            rows = orders.getOrdersByCustomerID(app.getCustomerId());
            rows.sort(Comparator.comparing(Orders::getOrderDate).reversed());

            List<Object[]> display = new ArrayList<>();
            for (Orders order : rows) {
                int count = 0;
                BigDecimal sum = BigDecimal.ZERO;
                for (OrderDetails d : orderDetails.getOrderDetails(order.getOrderID())) {
                    count += d.getQuantity();
                    sum = sum.add(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
                }
                display.add(new Object[] {order.getOrderID(), TitlePage.date(order.getOrderDate()),
                        order.getOrderStatus(), count, TitlePage.money(sum)});
            }
            TitlePage.setRows(orderTable, display);
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).getOrderID() == selectId) {
                    orderTable.setRowSelectionInterval(i, i);
                }
            }
            showDetails();
            if (rows.isEmpty()) {
                TitlePage.error(message, "You haven't placed any orders yet.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void showDetails() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            detailLabel.setText("Select an order to see what's in it.");
            TitlePage.setRows(detailTable, new ArrayList<>());
            cancel.setVisible(false);
            return;
        }
        Orders order = rows.get(row);
        detailLabel.setText("Items in order #" + order.getOrderID());
        cancel.setVisible(order.getOrderStatus().equals("Pending"));
        try {
            List<Object[]> display = new ArrayList<>();
            for (OrderDetails d : orderDetails.getOrderDetails(order.getOrderID())) {
                BigDecimal subtotal = d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity()));
                display.add(new Object[] {bookMap.get(d.getBookID()).getTitle(), d.getQuantity(),
                        TitlePage.money(d.getUnitPrice()), TitlePage.money(subtotal)});
            }
            TitlePage.setRows(detailTable, display);
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void cancelOrder() {
        int row = orderTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        int orderId = rows.get(row).getOrderID();
        try {
            transactions.cancelOrder(orderId);
            loadOrders(orderId);
            TitlePage.success(message, "Order #" + orderId + " was cancelled.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }
}
