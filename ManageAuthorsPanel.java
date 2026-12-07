import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.AuthorsDAO;
import dao.BookAuthorsDAO;
import model.Authors;
import model.BookAuthors;

public class ManageAuthorsPanel extends JPanel {

    private final AuthorsDAO authors = new AuthorsDAO();
    private final BookAuthorsDAO bookAuthors = new BookAuthorsDAO();
    private final JTable table = TitlePage.table("ID", "Name", "Books");
    private final JTextField name = TitlePage.field(14);
    private final JLabel message = TitlePage.message();
    private List<Object[]> rows = new ArrayList<>();
    private int selectedId = -1;

    public ManageAuthorsPanel() {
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
        box.add(TitlePage.label("Author name"), gc);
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
            Map<Integer, Integer> counts = new HashMap<>();
            for (BookAuthors link : bookAuthors.getAllBookAuthors()) {
                counts.merge(link.getAuthorID(), 1, Integer::sum);
            }
            rows = new ArrayList<>();
            for (Authors a : authors.getAllAuthors()) {
                rows.add(new Object[] {a.getAuthorID(), a.getAuthorName(), counts.getOrDefault(a.getAuthorID(), 0)});
            }
            TitlePage.setRows(table, rows);
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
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
            TitlePage.error(message, "Select an author first.");
            return;
        }
        if (text.isEmpty() || text.length() > 100) {
            TitlePage.error(message, "Enter a name.");
            return;
        }
        try {
            if (isNew) {
                authors.addAuthor(new Authors(text));
            } else {
                authors.updateAuthor(new Authors(selectedId, text));
            }
            load();
            TitlePage.success(message, isNew ? "Author added." : "Author updated.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void delete() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select an author first.");
            return;
        }
        try {
            if (bookAuthors.getBookIDsByAuthorID(selectedId).isEmpty()) {
                authors.deleteAuthor(selectedId);
                load();
                TitlePage.success(message, "Author deleted.");
            } else {
                TitlePage.error(message, "Has books, can't delete.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }
}
