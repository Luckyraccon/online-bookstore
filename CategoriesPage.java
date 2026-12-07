import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import dao.BookDAO;
import dao.CategoriesDAO;
import model.Book;
import model.Categories;

public class CategoriesPage extends JPanel {

    private final TitlePage app;
    private final SearchPage search;
    private final CategoriesDAO categories = new CategoriesDAO();
    private final BookDAO books = new BookDAO();
    private final JPanel grid = new JPanel(new GridLayout(0, 3, 12, 10));
    private final JLabel message = TitlePage.message();

    public CategoriesPage(TitlePage app, SearchPage search) {
        super(new BorderLayout());
        this.app = app;
        this.search = search;
        setBackground(Color.WHITE);

        grid.setOpaque(false);
        TitlePage.GradientPanel box = TitlePage.box();
        box.setLayout(new BorderLayout());
        box.add(grid, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.setOpaque(false);
        body.add(box, BorderLayout.NORTH);
        body.add(message, BorderLayout.CENTER);

        JPanel content = TitlePage.pageContent("Browse Categories");
        content.add(body, BorderLayout.CENTER);
        add(TitlePage.centered(content));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                load();
            }
        });
    }

    private void load() {
        grid.removeAll();
        message.setText(" ");
        try {
            Map<Integer, Integer> counts = new HashMap<>();
            for (Book book : books.getAllBooks()) {
                counts.merge(book.getCategoryID(), 1, Integer::sum);
            }
            for (Categories c : categories.getAllCategories()) {
                int id = c.getCategoryID();
                int count = counts.getOrDefault(id, 0);
                JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                cell.setOpaque(false);
                cell.add(TitlePage.link(c.getCategoryName(), () -> {
                    search.showCategory(id);
                    app.showPage("Search Books");
                }));
                JLabel bookCount = new JLabel("  (" + count + (count == 1 ? " book)" : " books)"));
                bookCount.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
                bookCount.setForeground(TitlePage.MUTED);
                cell.add(bookCount);
                grid.add(cell);
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
        grid.revalidate();
        grid.repaint();
    }
}
