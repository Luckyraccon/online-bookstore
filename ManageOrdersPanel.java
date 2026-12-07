import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.BookDAO;
import dao.CustomerDAO;
import dao.OrderDetailsDAO;
import dao.OrdersDAO;
import dao.TransactionDAO;
import model.Book;
import model.Customer;
import model.OrderDetails;
import model.Orders;

public class ManageOrdersPanel extends JPanel {

    private final OrdersDAO orders = new OrdersDAO();
    private final OrderDetailsDAO orderDetails = new OrderDetailsDAO();
    private final CustomerDAO customers = new CustomerDAO();
    private final BookDAO books = new BookDAO();
    private final TransactionDAO transactions = new TransactionDAO();
    private final JTable table = TitlePage.table("Order #", "Customer", "Date", "Status", "Total");
    private final JTable items = TitlePage.table("Title", "Qty");
    private final JLabel orderLabel = TitlePage.label("No order selected");
    private final JComboBox<String> status = TitlePage.combo();
    private final JLabel message = TitlePage.message();
    private List<Orders> rows = new ArrayList<>();
    private Map<Integer, Book> bookMap = new HashMap<>();
    private int selectedId = -1;

    public ManageOrdersPanel() {
        super(new BorderLayout(10, 0));
        setOpaque(false);

        TitlePage.widths(table, 55, 115, 130, 70, 60);
        TitlePage.widths(items, 160, 35);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });

        add(TitlePage.scroll(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
    }

    private JPanel buildForm() {
        TitlePage.GradientPanel box = TitlePage.box();
        box.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        box.add(orderLabel, gc);

        JScrollPane itemScroll = TitlePage.scroll(items);
        itemScroll.setPreferredSize(new Dimension(210, 120));
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 10, 0);
        box.add(itemScroll, gc);

        for (String s : new String[] {"Pending", "Shipped", "Delivered", "Cancelled"}) {
            status.addItem(s);
        }
        JPanel statusRow = new JPanel(new BorderLayout(8, 0));
        statusRow.setOpaque(false);
        statusRow.add(TitlePage.label("Status"), BorderLayout.WEST);
        statusRow.add(status, BorderLayout.CENTER);
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 10, 0);
        box.add(statusRow, gc);

        JButton update = TitlePage.retroButton("Update Status");
        update.addActionListener(e -> updateStatus());
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(update, gc);

        message.setPreferredSize(new Dimension(10, 16));
        gc.gridy = 4;
        gc.insets = new Insets(8, 0, 0, 0);
        box.add(message, gc);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(box, BorderLayout.NORTH);
        return holder;
    }

    public void load() {
        message.setText(" ");
        try {
            Map<Integer, String> customerNames = new HashMap<>();
            for (Customer c : customers.getAllCustomers()) {
                customerNames.put(c.getCustomerID(), c.getName());
            }
            bookMap = new HashMap<>();
            for (Book book : books.getAllBooks()) {
                bookMap.put(book.getBookID(), book);
            }
            rows = orders.getAllOrders();
            rows.sort(Comparator.comparing(Orders::getOrderID).reversed());

            List<Object[]> display = new ArrayList<>();
            for (Orders order : rows) {
                BigDecimal sum = BigDecimal.ZERO;
                for (OrderDetails d : orderDetails.getOrderDetails(order.getOrderID())) {
                    sum = sum.add(d.getUnitPrice().multiply(BigDecimal.valueOf(d.getQuantity())));
                }
                display.add(new Object[] {order.getOrderID(), customerNames.get(order.getCustomerID()),
                        TitlePage.date(order.getOrderDate()), order.getOrderStatus(), TitlePage.money(sum)});
            }
            int keep = selectedId;
            TitlePage.setRows(table, display);
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).getOrderID() == keep) {
                    table.setRowSelectionInterval(i, i);
                }
            }
            showDetails();
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row == -1) {
            selectedId = -1;
            orderLabel.setText("No order selected");
            TitlePage.setRows(items, new ArrayList<>());
            return;
        }
        Orders order = rows.get(row);
        selectedId = order.getOrderID();
        orderLabel.setText("Order #" + selectedId);
        status.setSelectedItem(order.getOrderStatus());
        message.setText(" ");
        try {
            List<Object[]> display = new ArrayList<>();
            for (OrderDetails d : orderDetails.getOrderDetails(selectedId)) {
                display.add(new Object[] {bookMap.get(d.getBookID()).getTitle(), d.getQuantity()});
            }
            TitlePage.setRows(items, display);
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void updateStatus() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select an order first.");
            return;
        }
        int orderId = selectedId;
        String newStatus = (String) status.getSelectedItem();
        try {
            boolean changed;
            if (newStatus.equals("Cancelled")) {
                changed = transactions.cancelOrder(orderId);
            } else {
                changed = !orders.getOrderByID(orderId).getOrderStatus().equals("Cancelled")
                        && orders.updateOrderStatus(orderId, newStatus);
            }
            if (changed) {
                load();
                TitlePage.success(message, "Order #" + orderId + " is now " + newStatus + ".");
            } else {
                TitlePage.error(message, "Cancelled orders can't change.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }
}
