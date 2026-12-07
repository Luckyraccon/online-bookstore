import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dao.CustomerDAO;
import dao.OrdersDAO;
import dao.TransactionDAO;
import model.Customer;
import model.Orders;

public class ManageCustomersPanel extends JPanel {

    private final CustomerDAO customers = new CustomerDAO();
    private final OrdersDAO orders = new OrdersDAO();
    private final TransactionDAO transactions = new TransactionDAO();
    private final JTable table = TitlePage.table("ID", "Name", "Email", "Orders");
    private final JTextField name = TitlePage.field(14);
    private final JTextField email = TitlePage.field(14);
    private final JLabel message = TitlePage.message();
    private List<Object[]> rows = new ArrayList<>();
    private int selectedId = -1;

    public ManageCustomersPanel() {
        super(new BorderLayout(10, 0));
        setOpaque(false);

        TitlePage.widths(table, 35, 120, 210, 50);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                selectedId = (int) rows.get(row)[0];
                name.setText((String) rows.get(row)[1]);
                email.setText((String) rows.get(row)[2]);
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
        box.add(TitlePage.label("Name"), gc);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 10, 0);
        box.add(name, gc);
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 6, 0);
        box.add(TitlePage.label("Email"), gc);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 10, 0);
        box.add(email, gc);

        JButton update = TitlePage.retroButton("Update");
        JButton delete = TitlePage.retroButton("Delete");
        JButton clear = TitlePage.retroButton("Clear");
        update.addActionListener(e -> update());
        delete.addActionListener(e -> delete());
        clear.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new GridLayout(2, 2, 6, 6));
        buttons.setOpaque(false);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 0, 0);
        box.add(buttons, gc);

        message.setPreferredSize(new Dimension(10, 16));
        gc.gridy = 5;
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
            for (Orders order : orders.getAllOrders()) {
                counts.merge(order.getCustomerID(), 1, Integer::sum);
            }
            rows = new ArrayList<>();
            for (Customer c : customers.getAllCustomers()) {
                rows.add(new Object[] {c.getCustomerID(), c.getName(), c.getEmail(), counts.getOrDefault(c.getCustomerID(), 0)});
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
        email.setText("");
        message.setText(" ");
    }

    private void update() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select a customer first.");
            return;
        }
        String nameText = name.getText().trim();
        String emailText = email.getText().trim();
        if (nameText.isEmpty() || !emailText.contains("@") || nameText.length() > 100 || emailText.length() > 100) {
            TitlePage.error(message, "Enter a name and email.");
            return;
        }
        try {
            customers.updateCustomer(new Customer(selectedId, nameText, emailText));
            load();
            TitlePage.success(message, "Customer updated.");
        } catch (SQLIntegrityConstraintViolationException ex) {
            TitlePage.error(message, "That email is already used.");
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }

    private void delete() {
        if (selectedId == -1) {
            TitlePage.error(message, "Select a customer first.");
            return;
        }
        try {
            if (transactions.deleteCustomer(selectedId)) {
                load();
                TitlePage.success(message, "Customer deleted.");
            } else {
                TitlePage.error(message, "Has orders, can't delete.");
            }
        } catch (SQLException ex) {
            TitlePage.error(message, "Database error. Is MySQL running?");
        }
    }
}
