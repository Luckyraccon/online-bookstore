import dao.CartDAO;
import dao.CartItemsDAO;
import model.Cart;
import model.CartItems;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.DefaultFormatter;
import java.awt.*;
import java.awt.event.*;
import java.awt.font.TextAttribute;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Main window for the Online Bookstore.
// Retro early-2000s web look: gradient banner and tab bar stay at the top,
// and each page (Home, Sign In, ...) swaps in underneath with a CardLayout.
public class TitlePage extends JFrame {

    // ---------- Theme ----------
    static final Color NAVY = new Color(0x1C3F75);
    static final Color NAVY_LIGHT = new Color(0x3B78B5);
    static final Color LINK = new Color(0x0033CC);
    static final Color LINK_HOVER = new Color(0xD4570B);
    static final Color ORANGE = new Color(0xF08A00);
    static final Color BOX_BORDER = new Color(0x7F9DB9);
    static final Color MUTED = new Color(0x5E5E5E);
    static final Color ERROR = new Color(0xB00000);
    static final Color SUCCESS = new Color(0x2E7D32);

    // Uses Verdana/Georgia on Windows, falls back to similar fonts elsewhere
    static final String BODY = pickFont("Verdana", "Tahoma", "DejaVu Sans", "SansSerif");
    static final String HEAD = pickFont("Georgia", "Gelasio", "Times New Roman", "Serif");

    private int cartCount = 0;

    // Signed-in customer (-1 / null means guest)
    private int customerId = -1;
    private String customerName = null;
    private int adminId = -1;

    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);
    private final Map<String, JLabel> tabs = new LinkedHashMap<>();
    private final java.util.Set<String> builtPages = new java.util.HashSet<>();
    private JLabel selectedTab;
    private JLabel welcome;
    private JLabel cartInfo;

    public TitlePage() {
        super("Online Bookstore - Home");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(bookStackImage(32));
        setContentPane(buildWindow());
        setSize(960, 680);
        setMinimumSize(new Dimension(860, 620));
        setLocationRelativeTo(null);
    }

    // ---------- Layout ----------

    private JPanel buildWindow() {
        JPanel background = new TiledBackground();
        background.setLayout(new BorderLayout());
        background.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(Color.WHITE);
        page.setBorder(new LineBorder(NAVY, 1));

        JPanel top = new JPanel(new BorderLayout());
        top.add(buildHeader(), BorderLayout.NORTH);
        top.add(buildNavBar(), BorderLayout.SOUTH);
        page.add(top, BorderLayout.NORTH);

        pages.setBackground(Color.WHITE);
        addPage("Home", buildHome());
        addPage("Sign In", new SignInPage(this));
        addPage("New Customer", new NewCustomerPage(this));
        SearchPage search = new SearchPage(this);
        addPage("Search Books", search);
        addPage("Categories", new CategoriesPage(this, search));
        addPage("My Cart", new CartPage(this));
        addPage("Order History", new OrderHistoryPage(this));
        addPage("Staff Login", new StaffPage(this));
        page.add(pages, BorderLayout.CENTER);

        background.add(page, BorderLayout.CENTER);
        return background;
    }

    private void addPage(String name, JComponent panel) {
        pages.add(panel, name);
        builtPages.add(name);
    }

    private JPanel buildHeader() {
        GradientPanel header = new GradientPanel(NAVY, NAVY_LIGHT, true);
        header.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        header.setBorder(new EmptyBorder(10, 6, 10, 16));

        header.add(new JLabel(new ImageIcon(bookStackImage(58))));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        ShadowText title = new ShadowText("Online Bookstore", new Font(HEAD, Font.BOLD, 34), Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        titles.add(title);
        header.add(titles);

        return header;
    }

    private JPanel buildNavBar() {
        GradientPanel nav = new GradientPanel(new Color(0xFAFAFA), new Color(0xCFCFCF), false);
        nav.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        nav.setBorder(new MatteBorder(1, 0, 1, 0, new Color(0x8C8C8C)));

        String[] names = {"Home", "Search Books", "Categories", "My Cart", "Order History", "Sign In", "Staff Login"};
        for (String name : names) {
            JLabel tab = navTab(name);
            tabs.put(name, tab);
            nav.add(tab);
        }
        selectTab("Home");
        return nav;
    }

    private JLabel navTab(String name) {
        JLabel tab = new JLabel(name);
        tab.setFont(new Font(BODY, Font.BOLD, 11));
        onHover(tab,
                () -> { if (tab != selectedTab) tab.setForeground(LINK_HOVER); },
                () -> { if (tab != selectedTab) tab.setForeground(NAVY); },
                () -> {
                    // The Sign In tab turns into Sign Out once someone is signed in
                    if (name.equals("Sign In") && isSignedIn()) {
                        signOut();
                    } else {
                        showPage(name);
                    }
                });
        return tab;
    }

    private void selectTab(String name) {
        Border divider = new MatteBorder(0, 0, 0, 1, new Color(0xA5A5A5));
        for (Map.Entry<String, JLabel> e : tabs.entrySet()) {
            JLabel tab = e.getValue();
            if (e.getKey().equals(name)) {
                tab.setOpaque(true);
                tab.setBackground(Color.WHITE);
                tab.setForeground(new Color(0xB35A00));
                tab.setBorder(new CompoundBorder(divider,
                        new CompoundBorder(new MatteBorder(3, 0, 0, 0, ORANGE), new EmptyBorder(4, 16, 7, 16))));
                selectedTab = tab;
            } else {
                tab.setOpaque(false);
                tab.setForeground(NAVY);
                tab.setBorder(new CompoundBorder(divider, new EmptyBorder(7, 16, 7, 16)));
            }
            tab.repaint();
        }
    }

    private JPanel buildHome() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setPreferredSize(new Dimension(720, 380));

        welcome = heading("Welcome, Guest!");
        content.add(welcome, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 14, 14));
        grid.setOpaque(false);
        grid.add(featureCard(RetroIcon.KEY, "Sign In", "Customers sign in with their email", () -> showPage("Sign In")));
        grid.add(featureCard(RetroIcon.NEW_USER, "New Customer", "Create an account in seconds", () -> showPage("New Customer")));
        grid.add(featureCard(RetroIcon.SEARCH, "Search Books", "By title, author, or ISBN", () -> showPage("Search Books")));
        grid.add(featureCard(RetroIcon.FOLDER, "Browse Categories", "From Classics to Cooking", () -> showPage("Categories")));
        grid.add(featureCard(RetroIcon.CART, "My Cart", cartCount + " items in your cart", () -> showPage("My Cart")));
        grid.add(featureCard(RetroIcon.BOX, "Order History", "Check the status of your orders", () -> showPage("Order History")));
        content.add(grid, BorderLayout.CENTER);

        return centered(content);
    }

    // ---------- Navigation and sign-in state ----------

    public void showPage(String name) {
        if (!builtPages.contains(name)) {
            JOptionPane.showMessageDialog(this,
                    "The " + name + " page is under construction.\nCheck back soon!",
                    "Coming Soon", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        cards.show(pages, name);
        if (tabs.containsKey(name)) {
            selectTab(name);
        }
        setTitle("Online Bookstore - " + name);
    }

    public boolean isSignedIn() {
        return customerId != -1;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void signIn(int id, String name) {
        customerId = id;
        customerName = name;
        welcome.setText("Welcome, " + name + "!");
        tabs.get("Sign In").setText("Sign Out");
        updateCart();
        showPage("Home");
    }

    public void signOut() {
        customerId = -1;
        customerName = null;
        welcome.setText("Welcome, Guest!");
        tabs.get("Sign In").setText("Sign In");
        updateCart();
        showPage("Home");
    }

    public Cart customerCart() throws SQLException {
        CartDAO carts = new CartDAO();
        Cart cart = carts.getCartByCustomerID(customerId);
        if (cart == null) {
            carts.createCart(customerId);
            cart = carts.getCartByCustomerID(customerId);
        }
        return cart;
    }

    public void updateCart() {
        cartCount = 0;
        try {
            if (isSignedIn()) {
                for (CartItems item : new CartItemsDAO().getCartItems(customerCart().getCartID())) {
                    cartCount += item.getQuantity();
                }
            }
        } catch (SQLException e) {
            cartCount = 0;
        }
        cartInfo.setText(cartCount + (cartCount == 1 ? " item" : " items") + " in your cart");
    }

    public boolean isStaff() {
        return adminId != -1;
    }

    public int getAdminId() {
        return adminId;
    }

    public void staffSignIn(int id) {
        adminId = id;
        tabs.get("Staff Login").setText("Staff Panel");
    }

    public void staffSignOut() {
        adminId = -1;
        tabs.get("Staff Login").setText("Staff Login");
    }

    // ---------- Shared pieces for every page ----------

    // Page heading with the orange line under it
    static JLabel heading(String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(new Font(HEAD, Font.BOLD, 26));
        heading.setForeground(NAVY);
        heading.setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, ORANGE), new EmptyBorder(0, 0, 4, 0)));
        return heading;
    }

    // Puts a page's content in a centered column near the top of the white area
    static JPanel centered(JComponent content) {
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.NORTH;
        gc.weighty = 1;
        gc.insets = new Insets(26, 20, 20, 20);
        body.add(content, gc);
        return body;
    }

    // Plain gray beveled button
    static JButton retroButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(BODY, Font.BOLD, 11));
        b.setBackground(new Color(0xD4D0C8));
        b.setForeground(Color.BLACK);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new CompoundBorder(new BevelBorder(BevelBorder.RAISED), new EmptyBorder(3, 14, 3, 14)));
        return b;
    }

    // Underlined blue text that acts like a link
    static JLabel link(String text, Runnable action) {
        JLabel l = new JLabel(text);
        l.setFont(underlined(new Font(BODY, Font.PLAIN, 11)));
        l.setForeground(LINK);
        onHover(l, () -> l.setForeground(LINK_HOVER), () -> l.setForeground(LINK), action);
        return l;
    }

    static JPanel pageContent(String title) {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setPreferredSize(new Dimension(720, 400));
        content.add(heading(title), BorderLayout.NORTH);
        return content;
    }

    static GradientPanel box() {
        GradientPanel box = new GradientPanel(Color.WHITE, new Color(0xE6EDF7), false);
        box.setBorder(new CompoundBorder(new LineBorder(BOX_BORDER), new EmptyBorder(12, 14, 12, 14)));
        return box;
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(BODY, Font.BOLD, 11));
        l.setForeground(NAVY);
        return l;
    }

    static JTextField field(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(new Font(BODY, Font.PLAIN, 12));
        return f;
    }

    static JPasswordField passwordField(int columns) {
        JPasswordField f = new JPasswordField(columns);
        f.setFont(new Font(BODY, Font.PLAIN, 12));
        return f;
    }

    static <T> JComboBox<T> combo() {
        JComboBox<T> c = new JComboBox<>();
        c.setFont(new Font(BODY, Font.PLAIN, 11));
        c.setBackground(Color.WHITE);
        return c;
    }

    static JSpinner spinner() {
        JSpinner s = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        s.setFont(new Font(BODY, Font.PLAIN, 11));
        ((DefaultFormatter) ((JSpinner.DefaultEditor) s.getEditor()).getTextField().getFormatter()).setCommitsOnValidEdit(true);
        return s;
    }

    static JLabel message() {
        JLabel m = new JLabel(" ");
        m.setFont(new Font(BODY, Font.PLAIN, 11));
        m.setForeground(ERROR);
        return m;
    }

    static void error(JLabel message, String text) {
        message.setForeground(ERROR);
        message.setText(text);
    }

    static void success(JLabel message, String text) {
        message.setForeground(SUCCESS);
        message.setText(text);
    }

    static JTable table(String... columns) {
        JTable table = new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        }) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(0xEEF3FA));
                }
                return c;
            }
        };
        table.setFont(new Font(BODY, Font.PLAIN, 11));
        table.setRowHeight(20);
        table.setGridColor(new Color(0xD5DDE8));
        table.setSelectionBackground(new Color(0xFFE7AE));
        table.setSelectionForeground(Color.BLACK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font(BODY, Font.BOLD, 11));
        table.getTableHeader().setBackground(NAVY);
        table.getTableHeader().setForeground(Color.WHITE);
        return table;
    }

    static void setRows(JTable table, List<Object[]> rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    static void widths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    static JScrollPane scroll(JComponent c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(new LineBorder(BOX_BORDER));
        s.getViewport().setBackground(Color.WHITE);
        return s;
    }

    static String money(BigDecimal amount) {
        return "$" + amount.setScale(2, RoundingMode.HALF_UP);
    }

    static String date(LocalDateTime date) {
        return date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a"));
    }

    static JPanel signInNotice(TitlePage app, String text) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        line.setOpaque(false);
        JLabel l = new JLabel(text + "  ");
        l.setFont(new Font(BODY, Font.PLAIN, 11));
        l.setForeground(MUTED);
        line.add(l);
        line.add(link("Sign in", () -> app.showPage("Sign In")));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(line, BorderLayout.NORTH);
        return holder;
    }

    // ---------- Small builders ----------

    private JPanel featureCard(RetroIcon icon, String title, String desc, Runnable action) {
        Color top = Color.WHITE, bottom = new Color(0xE6EDF7);
        Color hoverTop = new Color(0xFFF9E8), hoverBottom = new Color(0xFFE7AE);

        GradientPanel card = new GradientPanel(top, bottom, false);
        card.setLayout(new BorderLayout(12, 0));
        Border normal = new CompoundBorder(new LineBorder(BOX_BORDER), new EmptyBorder(10, 14, 10, 12));
        Border hover = new CompoundBorder(new LineBorder(ORANGE), new EmptyBorder(10, 14, 10, 12));
        card.setBorder(normal);

        card.add(new JLabel(icon), BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(0, 1, 0, 3));
        text.setOpaque(false);
        JLabel name = new JLabel(title);
        name.setFont(underlined(new Font(BODY, Font.BOLD, 13)));
        name.setForeground(LINK);
        JLabel info = new JLabel(desc);
        info.setFont(new Font(BODY, Font.PLAIN, 11));
        info.setForeground(MUTED);
        if (icon == RetroIcon.CART) {
            cartInfo = info;
        }
        text.add(name);
        text.add(info);

        JPanel middle = new JPanel(new GridBagLayout());
        middle.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        middle.add(text, gc);
        card.add(middle, BorderLayout.CENTER);

        onHover(card,
                () -> { card.setColors(hoverTop, hoverBottom); card.setBorder(hover); name.setForeground(LINK_HOVER); },
                () -> { card.setColors(top, bottom); card.setBorder(normal); name.setForeground(LINK); },
                action);
        return card;
    }

    static void onHover(JComponent c, Runnable enter, Runnable exit, Runnable click) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { enter.run(); }
            @Override public void mouseExited(MouseEvent e) { exit.run(); }
            @Override public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && c.contains(e.getPoint())) {
                    exit.run();
                    click.run();
                }
            }
        });
    }

    static Font underlined(Font f) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
        return f.deriveFont(attrs);
    }

    static String pickFont(String... names) {
        java.util.Set<String> installed = new java.util.HashSet<>(java.util.Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String n : names) {
            if (installed.contains(n)) {
                return n;
            }
        }
        return names[names.length - 1];
    }

    // ---------- Custom components ----------

    static class GradientPanel extends JPanel {
        private Color c1, c2;
        private final boolean horizontal;

        GradientPanel(Color c1, Color c2, boolean horizontal) {
            this.c1 = c1;
            this.c2 = c2;
            this.horizontal = horizontal;
        }

        void setColors(Color a, Color b) {
            c1 = a;
            c2 = b;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(horizontal
                    ? new GradientPaint(0, 0, c1, getWidth(), 0, c2)
                    : new GradientPaint(0, 0, c1, 0, getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    static class Item {
        final int id;
        final String name;

        Item(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // Light blue dotted background, like a tiled page background
    static class TiledBackground extends JPanel {
        private final TexturePaint texture;

        TiledBackground() {
            BufferedImage tile = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = tile.createGraphics();
            g.setColor(new Color(0xD8E2F0));
            g.fillRect(0, 0, 8, 8);
            g.setColor(new Color(0xC3D1E5));
            g.fillRect(0, 0, 1, 1);
            g.fillRect(4, 4, 1, 1);
            g.dispose();
            texture = new TexturePaint(tile, new Rectangle(0, 0, 8, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(texture);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // Big title text with a drop shadow
    static class ShadowText extends JComponent {
        private final String text;
        private final Color color;

        ShadowText(String text, Font font, Color color) {
            this.text = text;
            this.color = color;
            setFont(font);
            FontMetrics fm = getFontMetrics(font);
            setPreferredSize(new Dimension(fm.stringWidth(text) + 4, fm.getAscent() + fm.getDescent() + 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            int y = g2.getFontMetrics().getAscent();
            g2.setColor(new Color(0, 0, 0, 120));
            g2.drawString(text, 2, y + 2);
            g2.setColor(color);
            g2.drawString(text, 0, y);
            g2.dispose();
        }
    }

    // Hand-drawn icons so nothing depends on image files
    enum RetroIcon implements Icon {
        KEY, NEW_USER, SEARCH, FOLDER, CART, BOX;

        public int getIconWidth() { return 32; }
        public int getIconHeight() { return 32; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(x, y);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (this) {
                case KEY: {
                    Area key = new Area(new Ellipse2D.Double(3, 9, 14, 14));
                    key.add(new Area(new Rectangle2D.Double(15, 14, 15, 5)));
                    key.add(new Area(new Rectangle2D.Double(22, 18, 3, 5)));
                    key.add(new Area(new Rectangle2D.Double(27, 18, 3, 6)));
                    key.subtract(new Area(new Ellipse2D.Double(7, 13, 6, 6)));
                    g2.setPaint(new GradientPaint(0, 9, new Color(0xFFE27A), 0, 24, new Color(0xD9A21B)));
                    g2.fill(key);
                    g2.setColor(new Color(0x7A5A00));
                    g2.draw(key);
                    break;
                }
                case NEW_USER: {
                    g2.setPaint(new GradientPaint(0, 4, new Color(0x7FB2E5), 0, 30, new Color(0x2C5F9E)));
                    Shape body = new RoundRectangle2D.Double(3, 18, 20, 12, 12, 12);
                    Shape head = new Ellipse2D.Double(7, 5, 12, 12);
                    g2.fill(body);
                    g2.fill(head);
                    g2.setColor(NAVY);
                    g2.draw(body);
                    g2.draw(head);
                    g2.setColor(new Color(0x2E9E3E));
                    g2.fill(new Ellipse2D.Double(18, 2, 13, 13));
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.draw(new Line2D.Double(24.5, 5, 24.5, 12));
                    g2.draw(new Line2D.Double(21, 8.5, 28, 8.5));
                    break;
                }
                case SEARCH: {
                    g2.setColor(new Color(0x6B4A2B));
                    g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(19, 19, 28, 28));
                    Shape lens = new Ellipse2D.Double(3, 3, 19, 19);
                    g2.setPaint(new GradientPaint(3, 3, new Color(0xE6F3FF), 22, 22, new Color(0x9CC8EE)));
                    g2.fill(lens);
                    g2.setColor(new Color(0x555555));
                    g2.setStroke(new BasicStroke(3f));
                    g2.draw(lens);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Arc2D.Double(7, 7, 11, 11, 100, 70, Arc2D.OPEN));
                    break;
                }
                case FOLDER: {
                    Path2D back = new Path2D.Double();
                    back.moveTo(2, 8); back.lineTo(12, 8); back.lineTo(15, 11); back.lineTo(30, 11);
                    back.lineTo(30, 27); back.lineTo(2, 27); back.closePath();
                    g2.setColor(new Color(0xE0A82E));
                    g2.fill(back);
                    g2.setColor(new Color(0x8A6210));
                    g2.draw(back);
                    Shape front = new Rectangle2D.Double(2, 14, 28, 13);
                    g2.setPaint(new GradientPaint(0, 14, new Color(0xFFE48A), 0, 27, new Color(0xF2B83A)));
                    g2.fill(front);
                    g2.setColor(new Color(0x8A6210));
                    g2.draw(front);
                    break;
                }
                case CART: {
                    Path2D basket = new Path2D.Double();
                    basket.moveTo(8, 9); basket.lineTo(29, 9); basket.lineTo(26, 20); basket.lineTo(10, 20); basket.closePath();
                    g2.setColor(new Color(0xCFE0F2));
                    g2.fill(basket);
                    g2.setColor(new Color(0x3A3A3A));
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(basket);
                    g2.draw(new Line2D.Double(2, 5, 6, 5));
                    g2.draw(new Line2D.Double(6, 5, 11, 24));
                    g2.draw(new Line2D.Double(11, 24, 26, 24));
                    g2.setColor(new Color(0xC1531A));
                    g2.fill(new Ellipse2D.Double(10, 25, 5, 5));
                    g2.fill(new Ellipse2D.Double(22, 25, 5, 5));
                    break;
                }
                case BOX: {
                    Shape front = new Rectangle2D.Double(4, 11, 24, 18);
                    g2.setPaint(new GradientPaint(0, 11, new Color(0xE2B47E), 0, 29, new Color(0xB98450)));
                    g2.fill(front);
                    Path2D lid = new Path2D.Double();
                    lid.moveTo(4, 11); lid.lineTo(9, 4); lid.lineTo(23, 4); lid.lineTo(28, 11); lid.closePath();
                    g2.setColor(new Color(0xEDC895));
                    g2.fill(lid);
                    g2.setColor(new Color(0x6E4A22));
                    g2.draw(front);
                    g2.draw(lid);
                    g2.setColor(new Color(0xF7E6C4));
                    g2.fill(new Rectangle2D.Double(14, 4, 4, 25));
                    g2.setColor(new Color(0x6E4A22));
                    g2.draw(new Rectangle2D.Double(14, 4, 4, 25));
                    g2.setColor(new Color(0x2E9E3E));
                    g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.draw(new Line2D.Double(6, 21, 9, 24));
                    g2.draw(new Line2D.Double(9, 24, 13, 17));
                    break;
                }
            }
            g2.dispose();
        }
    }

    // Stack of three books, used for the logo and the window icon
    static BufferedImage bookStackImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(size / 58.0, size / 58.0);
        drawBook(g, 6, 38, 46, 14, new Color(0x2E6DB4));
        drawBook(g, 10, 24, 42, 14, new Color(0x2E8B3E));
        drawBook(g, 4, 10, 44, 14, new Color(0xB3261E));
        g.dispose();
        return img;
    }

    static void drawBook(Graphics2D g, int x, int y, int w, int h, Color cover) {
        g.setColor(new Color(0xFFF6DC));
        g.fillRect(x + w - 8, y + 2, 8, h - 4);
        g.setColor(new Color(0xD8C9A3));
        for (int i = y + 4; i < y + h - 2; i += 3) {
            g.drawLine(x + w - 7, i, x + w - 1, i);
        }
        g.setPaint(new GradientPaint(0, y, cover.brighter(), 0, y + h, cover.darker()));
        g.fillRoundRect(x, y, w - 6, h, 4, 4);
        g.setColor(new Color(0xFFD95A));
        g.fillRect(x + 6, y + 3, 2, h - 6);
        g.fillRect(x + 11, y + 3, 2, h - 6);
        g.setColor(cover.darker().darker());
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w - 6, h, 4, 4);
    }

    public static void main(String[] args) {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // keep the default look if Metal isn't available
        }
        SwingUtilities.invokeLater(() -> new TitlePage().setVisible(true));
    }
}
