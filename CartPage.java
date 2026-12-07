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
import dao.CartItemsDAO;
import dao.TransactionDAO;
import model.Book;
import model.CartItems;

public class CartPage extends JPanel {

    private final TitlePage app;
    private final CartItemsDAO cartItems = new CartItemsDAO();
    private final BookDAO books = new BookDAO();
    private final TransactionDAO transactions = new TransactionDAO();
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JTable table = TitlePage.table("Title", "Price", "Qty", "Subtotal");
    private final JSpinner quantity = TitlePage.spinner();
    private final JLabel total = TitlePage.label("Total: $0.00");
    private final JLabel message = TitlePage.message();
    private List<CartItems> items = new ArrayList<>();
    private Map<Integer, Book> bookMap = new HashMap<>();
    private int cartId;

    public CartPage(TitlePage app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Color.WHITE);

        body.setOpaque(false);
        body.add(TitlePage.signInNotice(app, "Please sign in to see your cart."), "guest");
        body.add(buildCart(), "cart");

        JPanel content = TitlePage.pageContent("My Cart");
        content.add(body, BorderLayout.CENTER);
        add(TitlePage.centered(content));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                message.setText(" ");
                if (app.isSignedIn()) {
                    cards.show(body, "cart");
                    loadItems();
                } else {
                    cards.show(body, "guest");
                }
            }
        });
    }

    private JPanel buildCart() {
        TitlePage.widths(table, 330, 90, 60, 100);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                quantity.setValue(items.get(row).getQuantity());
            }
        });

        JButton update = TitlePage.retroButton("Update Qty");
        JButton remove = TitlePage.retroButton("Remove");
        JButton checkout = TitlePage.retroButton("Checkout");
        update.addActionListener(e -> updateQuantity());
        remove.addActionListener(e -> removeItem());
        checkout.addActionListener(e -> checkout());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        left.setOpaque(false);
        left.add(TitlePage.label("Qty"));
        left.add(quantity);
        left.add(update);
        left.add(remove);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(total);
        right.add(checkout);

        JPanel buttons = new JPanel(new BorderLayout());
        buttons.setOpaque(false);
        buttons.add(left, BorderLayout.WEST);
        buttons.add(right, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(message, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setOpaque(false);
        panel.add(TitlePage.scroll(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void loadItems() {
        try {
            cartId = app.customerCart().getCartID();
            bookMap = new HashMap<>();
            for (Book book : books.getAllBooks()) {
                bookMap.put(book.getBookID(), book);
            }
            items = cartItems.getCartItems(cartId);
            items.sort(Comparator.comparing(item -> bookMap.get(item.getBookID()).getTitle()));

            List<Object[]> rows = new ArrayList<>();
            BigDecimal sum = BigDecimal.ZERO;
            for (CartItems item : items) {
                Book book = bookMap.get(item.getBookID());
                BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                rows.add(new Object[] {book.getTitle(), TitlePage.money(book.getPrice()), item.getQuantity(),
                        TitlePage.money(subtotal)});
                sum = sum.add(subtotal);
            }
            TitlePage.setRows(table, rows);
            total.setText("Total: " + TitlePage.money(sum));
            if (items.isEmpty()) {
                TitlePage.error(message, "Your cart is empty.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void updateQuantity() {
        int row = table.getSelectedRow();
        if (row == -1) {
            TitlePage.error(message, "Pick a book in your cart first.");
            return;
        }
        CartItems item = items.get(row);
        Book book = bookMap.get(item.getBookID());
        int qty = (int) quantity.getValue();
        if (qty > book.getStockQuantity()) {
            TitlePage.error(message, "Only " + book.getStockQuantity() + " of " + book.getTitle() + " in stock.");
            return;
        }
        try {
            cartItems.updateQuantity(cartId, item.getBookID(), qty);
            loadItems();
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).getBookID() == item.getBookID()) {
                    table.setRowSelectionInterval(i, i);
                }
            }
            app.updateCart();
            TitlePage.success(message, "Quantity updated.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void removeItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            TitlePage.error(message, "Pick a book in your cart first.");
            return;
        }
        CartItems item = items.get(row);
        String title = bookMap.get(item.getBookID()).getTitle();
        try {
            cartItems.removeCartItem(cartId, item.getBookID());
            loadItems();
            app.updateCart();
            TitlePage.success(message, "Removed " + title + " from your cart.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void checkout() {
        try {
            int orderId = transactions.placeOrder(app.getCustomerId());
            loadItems();
            app.updateCart();
            TitlePage.success(message, "Order #" + orderId + " placed! You can track it in Order History.");
        } catch (IllegalStateException ex) {
            TitlePage.error(message, ex.getMessage());
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }
}
