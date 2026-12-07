import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import dao.TransactionDAO;
import model.Customer;

public class NewCustomerPage extends JPanel {

    private final TitlePage app;
    private final TransactionDAO transactions = new TransactionDAO();
    private final JTextField name = TitlePage.field(26);
    private final JTextField email = TitlePage.field(26);
    private final JPasswordField password = TitlePage.passwordField(26);
    private final JLabel message = TitlePage.message();

    public NewCustomerPage(TitlePage app) {
        super(new BorderLayout());
        this.app = app;
        setBackground(Color.WHITE);

        JPanel lower = new JPanel();
        lower.setOpaque(false);
        lower.setLayout(new BoxLayout(lower, BoxLayout.Y_AXIS));
        lower.add(buildForm());
        lower.add(Box.createVerticalStrut(12));
        lower.add(buildSignInLine());

        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(lower, BorderLayout.NORTH);

        JPanel content = TitlePage.pageContent("New Customer");
        content.add(holder, BorderLayout.CENTER);
        add(TitlePage.centered(content));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                message.setText(" ");
                password.setText("");
                name.requestFocusInWindow();
            }
        });
    }

    private JPanel buildForm() {
        TitlePage.GradientPanel box = TitlePage.box();
        box.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;

        String[] labels = {"Full name", "Email address", "Password"};
        JComponent[] fields = {name, email, password};
        for (int i = 0; i < labels.length; i++) {
            gc.gridy = i * 2;
            gc.insets = new Insets(i == 0 ? 0 : 10, 0, 6, 0);
            box.add(TitlePage.label(labels[i]), gc);
            gc.gridy = i * 2 + 1;
            gc.insets = new Insets(0, 0, 0, 0);
            box.add(fields[i], gc);
        }

        JButton create = TitlePage.retroButton("Create Account");
        gc.gridy = 6;
        gc.insets = new Insets(12, 0, 0, 0);
        box.add(create, gc);

        gc.gridy = 7;
        gc.insets = new Insets(8, 0, 0, 0);
        box.add(message, gc);

        create.addActionListener(e -> createAccount());
        password.addActionListener(e -> createAccount());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(box);
        return row;
    }

    private JPanel buildSignInLine() {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        line.setOpaque(false);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel text = new JLabel("Already have an account?  ");
        text.setFont(new Font(TitlePage.BODY, Font.PLAIN, 11));
        text.setForeground(TitlePage.MUTED);
        line.add(text);
        line.add(TitlePage.link("Sign in", () -> app.showPage("Sign In")));
        return line;
    }

    private void createAccount() {
        String nameText = name.getText().trim();
        String emailText = email.getText().trim();
        String passText = new String(password.getPassword());
        if (nameText.isEmpty() || emailText.isEmpty() || passText.isEmpty()) {
            TitlePage.error(message, "Please fill in every box.");
            return;
        }
        if (!emailText.contains("@")) {
            TitlePage.error(message, "Please enter a real email address.");
            return;
        }
        if (nameText.length() > 100 || emailText.length() > 100 || passText.length() > 50) {
            TitlePage.error(message, "Name or email is too long, or password is over 50 characters.");
            return;
        }

        try {
            int id = transactions.registerCustomer(new Customer(nameText, emailText, passText));
            name.setText("");
            email.setText("");
            password.setText("");
            app.signIn(id, nameText);
        } catch (SQLIntegrityConstraintViolationException ex) {
            TitlePage.error(message, "That email already has an account.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Couldn't connect to the database. Is MySQL running?");
        }
    }
}
