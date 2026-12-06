import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import database.DatabaseConnection;

// Sign In page. Customers sign in with their email and password.
public class SignInPage extends JPanel {

    private final TitlePage app;
    private final JTextField email = new JTextField(26);
    private final JPasswordField password = new JPasswordField(26);
    private final JLabel message = new JLabel(" ");

    public SignInPage(TitlePage app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Color.WHITE);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setPreferredSize(new Dimension(720, 380));
        content.add(TitlePage.heading("Sign In"), BorderLayout.NORTH);

        JPanel lower = new JPanel();
        lower.setOpaque(false);
        lower.setLayout(new BoxLayout(lower, BoxLayout.Y_AXIS));
        lower.add(buildForm());
        lower.add(Box.createVerticalStrut(12));
        lower.add(buildNewCustomerLine());

        // Keeps the form and the line under it together at the top
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(lower, BorderLayout.NORTH);
        content.add(holder, BorderLayout.CENTER);

        add(TitlePage.centered(content));

        // Clear old messages and put the cursor in the box whenever this page opens
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                message.setText(" ");
                password.setText("");
                email.requestFocusInWindow();
            }
        });
    }

    private JPanel buildForm() {
        TitlePage.GradientPanel box = new TitlePage.GradientPanel(Color.WHITE, new Color(0xE6EDF7), false);
        box.setLayout(new GridBagLayout());
        box.setBorder(new CompoundBorder(new LineBorder(TitlePage.BOX_BORDER), new EmptyBorder(16, 18, 14, 18)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel("Email address");
        label.setFont(new Font(TitlePage.BODY, Font.BOLD, 11));
        label.setForeground(TitlePage.NAVY);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 6, 0);
        box.add(label, gc);

        email.setFont(new Font(TitlePage.BODY, Font.PLAIN, 12));
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(email, gc);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font(TitlePage.BODY, Font.BOLD, 11));
        passLabel.setForeground(TitlePage.NAVY);
        gc.gridy = 2;
        gc.insets = new Insets(10, 0, 6, 0);
        box.add(passLabel, gc);

        password.setFont(new Font(TitlePage.BODY, Font.PLAIN, 12));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(password, gc);

        JButton signIn = TitlePage.retroButton("Sign In");
        gc.gridy = 4;
        gc.insets = new Insets(12, 0, 0, 0);
        box.add(signIn, gc);

        message.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        message.setForeground(new Color(0xB00000));
        gc.gridy = 5;
        gc.insets = new Insets(8, 0, 0, 0);
        box.add(message, gc);

        signIn.addActionListener(e -> trySignIn());
        email.addActionListener(e -> trySignIn());
        password.addActionListener(e -> trySignIn());

        // Keep the box its natural width instead of stretching across the page
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(box);
        return row;
    }

    private JPanel buildNewCustomerLine() {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel text = new JLabel("New customer?  ");
        text.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        text.setForeground(TitlePage.MUTED);
        line.add(text);
        line.add(TitlePage.link("Create an account", () -> app.showPage("New Customer")));
        return line;
    }

    // TODO: move this query into CustomerDAO once it's written
    private void trySignIn() {
        String emailText = email.getText().trim();
        String passText = new String(password.getPassword());
        if (emailText.isEmpty()) {
            message.setText("Please enter your email address.");
            return;
        }
        if (passText.isEmpty()) {
            message.setText("Please enter your password.");
            return;
        }

        // Password is checked in Java because MySQL's = ignores upper/lower case
        String sql = "SELECT CustomerID, Name, Password FROM Customer WHERE Email = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailText);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString("Password").equals(passText)) {
                    int id = rs.getInt("CustomerID");
                    String name = rs.getString("Name");
                    email.setText("");
                    password.setText("");
                    message.setText(" ");
                    app.signIn(id, name);
                } else {
                    password.setText("");
                    message.setText("Wrong email or password.");
                }
            }
        } catch (SQLException ex) {
            message.setText("Couldn't connect to the database. Is MySQL running?");
        }
    }
}
