import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import dao.AdministratorDAO;
import model.Administrator;

public class StaffPage extends JPanel {

    private final TitlePage app;
    private final AdministratorDAO admins = new AdministratorDAO();
    private final CardLayout cards = new CardLayout();
    private final JTextField email = TitlePage.field(26);
    private final JPasswordField password = TitlePage.passwordField(26);
    private final JLabel message = TitlePage.message();
    private final JLabel signedInAs = new JLabel();
    private final CardLayout sectionCards = new CardLayout();
    private final JPanel sections = new JPanel(sectionCards);
    private final Map<String, JLabel> links = new LinkedHashMap<>();
    private final Map<String, Runnable> loaders = new LinkedHashMap<>();
    private String current = "Books";

    public StaffPage(TitlePage app) {
        this.app = app;
        setLayout(cards);
        setBackground(Color.WHITE);
        add(buildLogin(), "login");
        add(buildPanel(), "panel");

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (app.isStaff()) {
                    cards.show(StaffPage.this, "panel");
                    showSection(current);
                } else {
                    cards.show(StaffPage.this, "login");
                    message.setText(" ");
                    password.setText("");
                    email.requestFocusInWindow();
                }
            }
        });
    }

    private JPanel buildLogin() {
        TitlePage.GradientPanel box = TitlePage.box();
        box.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        box.add(TitlePage.label("Staff email"), gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(email, gc);
        gc.gridy = 2;
        gc.insets = new Insets(10, 0, 6, 0);
        box.add(TitlePage.label("Password"), gc);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(password, gc);

        JButton logIn = TitlePage.retroButton("Log In");
        gc.gridy = 4;
        gc.insets = new Insets(12, 0, 0, 0);
        box.add(logIn, gc);
        gc.gridy = 5;
        gc.insets = new Insets(8, 0, 0, 0);
        box.add(message, gc);

        logIn.addActionListener(e -> logIn());
        email.addActionListener(e -> logIn());
        password.addActionListener(e -> logIn());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(box);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(row, BorderLayout.NORTH);

        JPanel content = TitlePage.pageContent("Staff Login");
        content.add(holder, BorderLayout.CENTER);
        return TitlePage.centered(content);
    }

    private JPanel buildPanel() {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        String[] names = {"Books", "Authors", "Categories", "Orders", "Customers"};
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            if (i > 0) {
                left.add(separator());
            }
            JLabel link = new JLabel(name);
            TitlePage.onHover(link,
                    () -> { if (!name.equals(current)) link.setForeground(TitlePage.LINK_HOVER); },
                    () -> { if (!name.equals(current)) link.setForeground(TitlePage.LINK); },
                    () -> showSection(name));
            links.put(name, link);
            left.add(link);
        }

        signedInAs.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        signedInAs.setForeground(TitlePage.MUTED);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(signedInAs);
        right.add(TitlePage.link("Log Out", this::logOut));

        JPanel nav = new JPanel(new BorderLayout());
        nav.setOpaque(false);
        nav.add(left, BorderLayout.WEST);
        nav.add(right, BorderLayout.EAST);

        sections.setOpaque(false);
        ManageBooksPanel books = new ManageBooksPanel(app);
        ManageAuthorsPanel authors = new ManageAuthorsPanel();
        ManageCategoriesPanel categories = new ManageCategoriesPanel();
        ManageOrdersPanel orders = new ManageOrdersPanel();
        ManageCustomersPanel customers = new ManageCustomersPanel();
        addSection("Books", books, books::load);
        addSection("Authors", authors, authors::load);
        addSection("Categories", categories, categories::load);
        addSection("Orders", orders, orders::load);
        addSection("Customers", customers, customers::load);

        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.add(nav, BorderLayout.NORTH);
        inner.add(sections, BorderLayout.CENTER);

        JPanel content = TitlePage.pageContent("Staff Panel");
        content.setPreferredSize(new Dimension(720, 420));
        content.add(inner, BorderLayout.CENTER);
        return TitlePage.centered(content);
    }

    private JLabel separator() {
        JLabel l = new JLabel("   |   ");
        l.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        l.setForeground(TitlePage.MUTED);
        return l;
    }

    private void addSection(String name, JComponent panel, Runnable loader) {
        sections.add(panel, name);
        loaders.put(name, loader);
    }

    private void showSection(String name) {
        current = name;
        for (Map.Entry<String, JLabel> e : links.entrySet()) {
            JLabel link = e.getValue();
            if (e.getKey().equals(name)) {
                link.setFont(new Font(TitlePage.BODY, Font.BOLD, 11));
                link.setForeground(new Color(0xB35A00));
            } else {
                link.setFont(TitlePage.underlined(new Font(TitlePage.BODY, Font.PLAIN, 11)));
                link.setForeground(TitlePage.LINK);
            }
        }
        sectionCards.show(sections, name);
        loaders.get(name).run();
    }

    private void logIn() {
        String emailText = email.getText().trim();
        String passText = new String(password.getPassword());
        if (emailText.isEmpty() || passText.isEmpty()) {
            TitlePage.error(message, "Please enter your email and password.");
            return;
        }
        try {
            Administrator admin = admins.login(emailText, passText);
            if (admin == null) {
                password.setText("");
                TitlePage.error(message, "Wrong email or password.");
                return;
            }
            email.setText("");
            password.setText("");
            message.setText(" ");
            app.staffSignIn(admin.getAdminID());
            signedInAs.setText("Signed in as " + admin.getName() + "   |   ");
            cards.show(this, "panel");
            showSection("Books");
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }

    private void logOut() {
        app.staffSignOut();
        current = "Books";
        cards.show(this, "login");
        message.setText(" ");
    }
}
