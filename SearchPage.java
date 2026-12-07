import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.AuthorsDAO;
import dao.BookAuthorsDAO;
import dao.BookDAO;
import dao.CartItemsDAO;
import dao.CategoriesDAO;
import model.Authors;
import model.Book;
import model.BookAuthors;
import model.CartItems;
import model.Categories;

public class SearchPage extends JPanel {

    private final TitlePage app;
    private final BookDAO books = new BookDAO();
    private final AuthorsDAO authors = new AuthorsDAO();
    private final BookAuthorsDAO bookAuthors = new BookAuthorsDAO();
    private final CategoriesDAO categories = new CategoriesDAO();
    private final CartItemsDAO cartItems = new CartItemsDAO();
    private final JTextField searchBox = TitlePage.field(24);
    private final JComboBox<TitlePage.Item> category = TitlePage.combo();
    private final JTable table = TitlePage.table("Title", "Author", "Category", "Price", "In Stock");
    private final JSpinner quantity = TitlePage.spinner();
    private final JLabel message = TitlePage.message();
    private List<Book> results = new ArrayList<>();
    private boolean loading = false;
    private int startCategory = 0;

    public SearchPage(TitlePage app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Color.WHITE);

        JButton searchButton = TitlePage.retroButton("Search");
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchBox);
        searchRow.add(category);
        searchRow.add(searchButton);

        TitlePage.widths(table, 230, 170, 130, 70, 60);

        JButton addButton = TitlePage.retroButton("Add to Cart");
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        addRow.setOpaque(false);
        addRow.add(TitlePage.label("Qty"));
        addRow.add(quantity);
        addRow.add(addButton);
        addRow.add(message);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(searchRow, BorderLayout.NORTH);
        body.add(TitlePage.scroll(table), BorderLayout.CENTER);
        body.add(addRow, BorderLayout.SOUTH);

        JPanel content = TitlePage.pageContent("Search Books");
        content.add(body, BorderLayout.CENTER);
        add(TitlePage.centered(content));

        searchButton.addActionListener(e -> search());
        searchBox.addActionListener(e -> search());
        category.addActionListener(e -> {
            if (!loading) {
                search();
            }
        });
        addButton.addActionListener(e -> addToCart());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                searchBox.setText("");
                loadCategories(startCategory);
                startCategory = 0;
                search();
            }
        });
    }

    public void showCategory(int categoryId) {
        startCategory = categoryId;
    }

    private void loadCategories(int selectId) {
        loading = true;
        category.removeAllItems();
        category.addItem(new TitlePage.Item(0, "All Categories"));
        try {
            for (Categories c : categories.getAllCategories()) {
                TitlePage.Item item = new TitlePage.Item(c.getCategoryID(), c.getCategoryName());
                category.addItem(item);
                if (item.id == selectId) {
                    category.setSelectedItem(item);
                }
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
        loading = false;
    }

    private int selectedCategory() {
        TitlePage.Item item = (TitlePage.Item) category.getSelectedItem();
        return item == null ? 0 : item.id;
    }

    private void search() {
        String text = searchBox.getText().trim().toLowerCase();
        int categoryId = selectedCategory();
        try {
            Map<Integer, String> categoryNames = new HashMap<>();
            for (Categories c : categories.getAllCategories()) {
                categoryNames.put(c.getCategoryID(), c.getCategoryName());
            }
            Map<Integer, String> authorNames = new HashMap<>();
            for (Authors a : authors.getAllAuthors()) {
                authorNames.put(a.getAuthorID(), a.getAuthorName());
            }
            Map<Integer, List<String>> authorsByBook = new HashMap<>();
            for (BookAuthors link : bookAuthors.getAllBookAuthors()) {
                authorsByBook.computeIfAbsent(link.getBookID(), k -> new ArrayList<>()).add(authorNames.get(link.getAuthorID()));
            }

            List<Book> all = books.getAllBooks();
            all.sort(Comparator.comparing(Book::getTitle));
            results = new ArrayList<>();
            List<Object[]> rows = new ArrayList<>();
            for (Book book : all) {
                List<String> names = authorsByBook.getOrDefault(book.getBookID(), new ArrayList<>());
                Collections.sort(names);
                String authorText = String.join(", ", names);
                boolean matches = book.getTitle().toLowerCase().contains(text)
                        || book.getIsbn().contains(text)
                        || authorText.toLowerCase().contains(text);
                if (matches && (categoryId == 0 || book.getCategoryID() == categoryId)) {
                    results.add(book);
                    rows.add(new Object[] {book.getTitle(), authorText, categoryNames.get(book.getCategoryID()),
                            TitlePage.money(book.getPrice()), book.getStockQuantity()});
                }
            }
            TitlePage.setRows(table, rows);
            if (results.isEmpty()) {
                TitlePage.error(message, "No books matched your search.");
            } else {
                message.setText(" ");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void addToCart() {
        if (!app.isSignedIn()) {
            TitlePage.error(message, "Please sign in to add books to your cart.");
            return;
        }
        int row = table.getSelectedRow();
        if (row == -1) {
            TitlePage.error(message, "Pick a book from the list first.");
            return;
        }

        Book book = results.get(row);
        int stock = book.getStockQuantity();
        int qty = (int) quantity.getValue();
        try {
            int cartId = app.customerCart().getCartID();
            CartItems existing = cartItems.getCartItem(cartId, book.getBookID());
            int inCart = existing == null ? 0 : existing.getQuantity();
            if (stock == 0) {
                TitlePage.error(message, "Sorry, that book is out of stock.");
            } else if (inCart + qty > stock) {
                TitlePage.error(message, "Only " + stock + " in stock (" + inCart + " already in your cart).");
            } else {
                if (existing == null) {
                    cartItems.addCartItem(new CartItems(cartId, book.getBookID(), qty));
                } else {
                    cartItems.updateQuantity(cartId, book.getBookID(), inCart + qty);
                }
                app.updateCart();
                TitlePage.success(message, "Added " + book.getTitle() + " to your cart.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }
}
