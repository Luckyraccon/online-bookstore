import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.AuthorsDAO;
import dao.BookAuthorsDAO;
import dao.BookDAO;
import dao.CategoriesDAO;
import dao.TransactionDAO;
import model.Authors;
import model.Book;
import model.Categories;

public class ManageBooksPanel extends JPanel {

    private final TitlePage app;
    private final BookDAO books = new BookDAO();
    private final CategoriesDAO categories = new CategoriesDAO();
    private final AuthorsDAO authors = new AuthorsDAO();
    private final BookAuthorsDAO bookAuthors = new BookAuthorsDAO();
    private final TransactionDAO transactions = new TransactionDAO();
    private final JTable table = TitlePage.table("ID", "Title", "Category", "Price", "Stock");
    private final JTextField title = TitlePage.field(13);
    private final JTextField isbn = TitlePage.field(13);
    private final JTextField price = TitlePage.field(13);
    private final JTextField stock = TitlePage.field(13);
    private final JComboBox<TitlePage.Item> category = TitlePage.combo();
    private final DefaultListModel<TitlePage.Item> authorModel = new DefaultListModel<>();
    private final JList<TitlePage.Item> authorList = new JList<>(authorModel);
    private final JLabel message = TitlePage.message();
    private List<Book> rows = new ArrayList<>();
    private int selectedId = -1;

    public ManageBooksPanel(TitlePage app) {
        super(new BorderLayout(10, 0));
        this.app = app;
        setOpaque(false);

        TitlePage.widths(table, 35, 180, 115, 60, 45);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        add(TitlePage.scroll(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
    }

    private JPanel buildForm() {
        TitlePage.GradientPanel box = TitlePage.box();
        box.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;

        authorList.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        authorList.setVisibleRowCount(4);
        authorList.setSelectionBackground(new Color(0xFFE7AE));
        authorList.setSelectionForeground(Color.BLACK);

        String[] labels = {"Title", "ISBN", "Price", "Stock", "Category", "Authors"};
        JComponent[] fields = {title, isbn, price, stock, category, TitlePage.scroll(authorList)};
        for (int i = 0; i < labels.length; i++) {
            gc.gridy = i;
            gc.gridx = 0;
            gc.anchor = i == 5 ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
            gc.insets = new Insets(i == 5 ? 3 : 0, 0, 6, 8);
            box.add(TitlePage.label(labels[i]), gc);
            gc.gridx = 1;
            gc.insets = new Insets(0, 0, 6, 0);
            box.add(fields[i], gc);
        }

        JButton add = TitlePage.retroButton("Add");
        JButton update = TitlePage.retroButton("Update");
        JButton delete = TitlePage.retroButton("Delete");
        JButton clear = TitlePage.retroButton("Clear");
        add.addActionListener(e -> save(true));
        update.addActionListener(e -> save(false));
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        gc.gridx = 0;
        gc.gridy = labels.length;
        gc.gridwidth = 2;
        gc.insets = new Insets(4, 0, 0, 0);
        box.add(buttons, gc);

        message.setPreferredSize(new Dimension(10, 16));
        gc.gridy++;
        gc.insets = new Insets(8, 0, 0, 0);
        box.add(message, gc);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(box, BorderLayout.NORTH);
        return holder;
    }

    public void load() {
        clearForm();
        try {
            Map<Integer, String> categoryNames = new HashMap<>();
            category.removeAllItems();
            for (Categories c : categories.getAllCategories()) {
                category.addItem(new TitlePage.Item(c.getCategoryID(), c.getCategoryName()));
                categoryNames.put(c.getCategoryID(), c.getCategoryName());
            }
            authorModel.clear();
            for (Authors a : authors.getAllAuthors()) {
                authorModel.addElement(new TitlePage.Item(a.getAuthorID(), a.getAuthorName()));
            }
            rows = books.getAllBooks();
            rows.sort(Comparator.comparing(Book::getBookID));
            List<Object[]> display = new ArrayList<>();
            for (Book book : rows) {
                display.add(new Object[] {book.getBookID(), book.getTitle(), categoryNames.get(book.getCategoryID()),
                        TitlePage.money(book.getPrice()), book.getStockQuantity()});
            }
            TitlePage.setRows(table, display);
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return;
        }
        Book book = rows.get(row);
        selectedId = book.getBookID();
        title.setText(book.getTitle());
        isbn.setText(book.getIsbn());
        price.setText(book.getPrice().toString());
        stock.setText(String.valueOf(book.getStockQuantity()));
        for (int i = 0; i < category.getItemCount(); i++) {
            if (category.getItemAt(i).id == book.getCategoryID()) {
                category.setSelectedIndex(i);
            }
        }
        message.setText(" ");
        try {
            List<Integer> ids = new ArrayList<>();
            for (Authors a : bookAuthors.getAuthorsByBookID(selectedId)) {
                ids.add(a.getAuthorID());
            }
            authorList.clearSelection();
            for (int i = 0; i < authorModel.size(); i++) {
                if (ids.contains(authorModel.get(i).id)) {
                    authorList.addSelectionInterval(i, i);
                    authorList.ensureIndexIsVisible(i);
                }
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void clearForm() {
        table.clearSelection();
        selectedId = -1;
        title.setText("");
        isbn.setText("");
        price.setText("");
        stock.setText("");
        if (category.getItemCount() > 0) {
            category.setSelectedIndex(0);
        }
        authorList.clearSelection();
        message.setText(" ");
    }

    private void save(boolean isNew) {
        if (!isNew && selectedId == -1) {
            TitlePage.error(message, "Select a book first.");
            return;
        }
        String titleText = title.getText().trim();
        String isbnText = isbn.getText().trim();
        if (titleText.isEmpty() || titleText.length() > 200) {
            TitlePage.error(message, "Enter a title.");
            return;
        }
        if (!isbnText.matches("\\d{13}")) {
            TitlePage.error(message, "ISBN must be 13 digits.");
            return;
        }

        BigDecimal priceValue;
        int stockValue;
        try {
            priceValue = new BigDecimal(price.getText().trim()).setScale(2, RoundingMode.HALF_UP);
            stockValue = Integer.parseInt(stock.getText().trim());
        } catch (NumberFormatException ex) {
            TitlePage.error(message, "Price and stock must be numbers.");
            return;
        }
        if (priceValue.signum() < 0 || stockValue < 0) {
            TitlePage.error(message, "No negative price or stock.");
            return;
        }
        if (priceValue.compareTo(new BigDecimal("999999.99")) > 0) {
            TitlePage.error(message, "Price is too high.");
            return;
        }

        TitlePage.Item cat = (TitlePage.Item) category.getSelectedItem();
        List<Integer> authorIds = new ArrayList<>();
        for (TitlePage.Item author : authorList.getSelectedValuesList()) {
            authorIds.add(author.id);
        }
        if (cat == null) {
            TitlePage.error(message, "Add a category first.");
            return;
        }
        if (authorIds.isEmpty()) {
            TitlePage.error(message, "Pick at least one author.");
            return;
        }

        Book book = new Book(isNew ? 0 : selectedId, titleText, isbnText, priceValue, stockValue, cat.id, app.getAdminId());
        try {
            if (isNew) {
                transactions.addBook(book, authorIds);
            } else {
                transactions.updateBook(book, authorIds);
            }
            load();
            TitlePage.success(message, isNew ? "Book added." : "Book updated.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            TitlePage.error(message, "That ISBN is already used.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void delete() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select a book first.");
            return;
        }
        try {
            if (transactions.deleteBook(selectedId)) {
                load();
                TitlePage.success(message, "Book deleted.");
            } else {
                TitlePage.error(message, "Book has orders, can't delete.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }
}
