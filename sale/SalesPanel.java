package sale;

import customer.*;
import employee.*;
import exception.*;
import product.*;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class SalesPanel extends JPanel {
    private final CustomerService customers;
    private final JTextField code = new JTextField(12), name = new JTextField(),
            phone = new JTextField(), quantity = new JTextField(), discount = new JTextField("0");
    private final JLabel points = new JLabel("0");

    public SalesPanel(ProductService products, CustomerService customers)
            throws IOException, InvalidInputException {
        this.customers = customers;

        ArrayList<Product> list = new ArrayList<>();
        JComboBox<String> typeBox = new JComboBox<>();
        for (String t : products.getTypes()) typeBox.addItem(t);
        JComboBox<String> productBox = new JComboBox<>();

        // show only the products of the selected type
        Runnable showProducts = () -> {
            list.clear();
            productBox.removeAllItems();
            for (Product p : products.getAll()) {
                if (p.getType().equals(typeBox.getSelectedItem())) {
                    list.add(p);
                    productBox.addItem(p.getId() + " - " + p.getName());
                }
            }
        };
        typeBox.addActionListener(e -> showProducts.run());
        showProducts.run();

        JComboBox<String> staffBox = new JComboBox<>();
        for (Employee em : new EmployeeService().getAll()) {
            String[] data = em.toFileString().split(",");
            staffBox.addItem(data[0] + " - " + data[1]);
        }
        JComboBox<String> payment = new JComboBox<>(new String[]{"Cash", "bKash", "Nagad", "Card"});
        JCheckBox usePoints = new JCheckBox("Use points");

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
        form.add(new JLabel("Member points"));
        form.add(points);
        form.add(new JLabel("Product type"));
        form.add(typeBox);
        form.add(new JLabel("Product"));
        form.add(productBox);
        form.add(new JLabel("Quantity"));
        form.add(quantity);
        form.add(new JLabel("Discount % (max 10)"));
        form.add(discount);
        form.add(new JLabel("Payment"));
        form.add(payment);
        form.add(new JLabel("Sold by (staff)"));
        form.add(staffBox);
        form.add(usePoints);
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
            points.setText("0");
            name.setEditable(true);
            phone.setEditable(true);
        });

        sell.addActionListener(e -> {
            try {
                int index = productBox.getSelectedIndex();
                if (index < 0) throw new InvalidInputException("No product of this type");
                if (staffBox.getSelectedIndex() < 0) {
                    throw new InvalidInputException("Add an employee first");
                }
                String staff = ((String) staffBox.getSelectedItem()).split(" - ")[0];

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
                        Double.parseDouble(discount.getText().trim()),
                        (String) payment.getSelectedItem(), staff, usePoints.isSelected());
                if (isNew) customers.add(customer);   // saved only after a successful sale

                JTextArea area = new JTextArea(invoice);
                area.setEditable(false);
                JOptionPane.showMessageDialog(this, area, "Invoice", JOptionPane.PLAIN_MESSAGE);
                fill(customer);
                quantity.setText("");
                discount.setText("0");
                usePoints.setSelected(false);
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
        try {
            points.setText(String.valueOf(new SaleService().getPoints(data[0])));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not read points: " + ex.getMessage());
        }
    }
}