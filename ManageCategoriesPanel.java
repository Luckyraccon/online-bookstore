import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.BookDAO;
import dao.CategoriesDAO;
import model.Book;
import model.Categories;

public class ManageCategoriesPanel extends JPanel {

    private final CategoriesDAO categories = new CategoriesDAO();
    private final BookDAO books = new BookDAO();
    private final JTable table = TitlePage.table("ID", "Name", "Books");
    private final JTextField name = TitlePage.field(14);
    private final JLabel message = TitlePage.message();
    private List<Object[]> rows = new ArrayList<>();
    private int selectedId = -1;

    public ManageCategoriesPanel() {
        super(new BorderLayout(10, 0));
        setOpaque(false);

        TitlePage.widths(table, 40, 300, 60);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                selectedId = (int) rows.get(row)[0];
                name.setText((String) rows.get(row)[1]);
                message.setText(" ");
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
        box.add(TitlePage.label("Category name"), gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 10, 0);
        box.add(name, gc);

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
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(buttons, gc);

        message.setPreferredSize(new Dimension(10, 16));
        gc.gridy = 3;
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
            rows = new ArrayList<>();
            Map<Integer, Integer> counts = bookCounts();
            for (Categories c : categories.getAllCategories()) {
                rows.add(new Object[] {c.getCategoryID(), c.getCategoryName(), counts.getOrDefault(c.getCategoryID(), 0)});
            }
            TitlePage.setRows(table, rows);
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private Map<Integer, Integer> bookCounts() throws SQLException {
        Map<Integer, Integer> counts = new HashMap<>();
        for (Book book : books.getAllBooks()) {
            counts.merge(book.getCategoryID(), 1, Integer::sum);
        }
        return counts;
    }

    private void clearForm() {
        table.clearSelection();
        selectedId = -1;
        name.setText("");
        message.setText(" ");
    }

    private void save(boolean isNew) {
        String text = name.getText().trim();
        if (!isNew && selectedId == -1) {
            TitlePage.error(message, "Select a category first.");
            return;
        }
        if (text.isEmpty() || text.length() > 100) {
            TitlePage.error(message, "Enter a name.");
            return;
        }
        try {
            if (isNew) {
                categories.addCategory(new Categories(text));
            } else {
                categories.updateCategory(new Categories(selectedId, text));
            }
            load();
            TitlePage.success(message, isNew ? "Category added." : "Category updated.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void delete() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select a category first.");
            return;
        }
        try {
            if (bookCounts().getOrDefault(selectedId, 0) == 0) {
                categories.deleteCategory(selectedId);
                load();
                TitlePage.success(message, "Category deleted.");
            } else {
                TitlePage.error(message, "Has books, can't delete.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }
}
