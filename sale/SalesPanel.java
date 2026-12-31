package sale;

import customer.*;
import exception.*;
import product.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class SalesPanel extends JPanel {
    private final CustomerService customers;
    private final JTextField code = new JTextField(12), name = new JTextField(),
            phone = new JTextField(), quantity = new JTextField(), discount = new JTextField("0");

    public SalesPanel(ProductService products, CustomerService customers) {
        this.customers = customers;

        ArrayList<Product> list = new ArrayList<>(products.getAll());
        JComboBox<String> productBox = new JComboBox<>();
        for (Product p : list) productBox.addItem(p.getId() + " - " + p.getName());

        JButton find = new JButton("Find old customer");
        JButton fresh = new JButton("New customer");
        JButton sell = new JButton("Sell");

        setLayout(new GridBagLayout());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Customer code"));
        form.add(code);
        form.add(find);
        form.add(fresh);
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Phone"));
        form.add(phone);
        form.add(new JLabel("Product"));
        form.add(productBox);
        form.add(new JLabel("Quantity"));
        form.add(quantity);
        form.add(new JLabel("Discount % (max 10)"));
        form.add(discount);
        form.add(new JLabel());
        form.add(sell);
        add(form);

        find.addActionListener(e -> {
            Customer c = lookup(code.getText().trim());
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Code not found. Press New customer");
                return;
            }
            fill(c);
        });

        fresh.addActionListener(e -> {
            code.setText(nextCode());
            name.setText("");
            phone.setText("");
            name.setEditable(true);
            phone.setEditable(true);
        });

        sell.addActionListener(e -> {
            try {
                int index = productBox.getSelectedIndex();
                if (index < 0) throw new InvalidInputException("Add a product first");

                String id = code.getText().trim();
                Customer customer = lookup(id);
                boolean isNew = customer == null;
                if (isNew) {
                    if (!id.equals(nextCode())) {
                        throw new RecordNotFoundException("Find an old customer or press New customer");
                    }
                    for (Customer old : customers.getAll()) {
                        if (old.toFileString().endsWith("," + phone.getText().trim())) {
                            throw new DuplicateRecordException("Phone already used by " + old.getId());
                        }
                    }
                    customer = new Customer(id, name.getText(), phone.getText().trim());
                }

                String invoice = new SaleService().sell(products, list.get(index), customer,
                        Integer.parseInt(quantity.getText().trim()),
                        Double.parseDouble(discount.getText().trim()));
                if (isNew) customers.add(customer);   // saved only after a successful sale

                JTextArea area = new JTextArea(invoice);
                area.setEditable(false);
                JOptionPane.showMessageDialog(this, area, "Invoice", JOptionPane.PLAIN_MESSAGE);
                fill(customer);
                quantity.setText("");
                discount.setText("0");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Quantity and discount must be numbers");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
    }

    private Customer lookup(String id) {
        for (Customer c : customers.getAll()) {
            if (c.getId().equalsIgnoreCase(id)) return c;
        }
        return null;
    }

    private String nextCode() {
        int number = 1;
        while (lookup("C" + number) != null) number++;
        return "C" + number;
    }

    private void fill(Customer c) {
        String[] data = c.toFileString().split(",");
        code.setText(data[0]);
        name.setText(data[1]);
        phone.setText(data[2]);
        name.setEditable(false);
        phone.setEditable(false);
    }
}