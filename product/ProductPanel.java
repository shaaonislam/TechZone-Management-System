package product;

import exception.InvalidInputException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductPanel extends JPanel {
    private final ProductService service;
    private final JComboBox<String> type = new JComboBox<>();
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All"});
    private final JTextField newType = new JTextField(10), warranty = new JTextField(4);
    private final JTextField id = new JTextField(), name = new JTextField(),
            price = new JTextField(), stock = new JTextField(), buyPrice = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{
            "Type", "ID", "Name", "Selling price", "Stock", "Buying price", "Profit each"}, 0);
    private final JTable table = new JTable(model);

    private interface Action { void run() throws Exception; }

    public ProductPanel(ProductService service) {
        super(new BorderLayout(10, 10));
        this.service = service;
        for (String t : service.getTypes()) {
            type.addItem(t);
            filter.addItem(t);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        String[] labels = {"Type", "ID", "Name", "Buying price", "Selling price", "Stock"};
        JComponent[] inputs = {type, id, name, buyPrice, price, stock};
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(inputs[i]);
        }

        JPanel buttons = new JPanel();
        addButton(buttons, "Add", () -> service.add(readForm()));
        addButton(buttons, "Update", () -> service.update(readForm()));
        addButton(buttons, "Delete", () -> service.delete(id.getText().trim()));

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.setDefaultEditor(Object.class, null);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            type.setSelectedItem(model.getValueAt(row, 0));
            id.setText(model.getValueAt(row, 1).toString());
            name.setText(model.getValueAt(row, 2).toString());
            price.setText(model.getValueAt(row, 3).toString());
            stock.setText(model.getValueAt(row, 4).toString());
            buyPrice.setText(model.getValueAt(row, 5).toString());
        });

        JPanel typeBar = new JPanel();
        typeBar.add(new JLabel("New type"));
        typeBar.add(newType);
        typeBar.add(new JLabel("Warranty (months)"));
        typeBar.add(warranty);
        addButton(typeBar, "Add type", () -> {
            String t = newType.getText().trim();
            service.addType(t, Integer.parseInt(warranty.getText().trim()));
            type.addItem(t);
            filter.addItem(t);
            newType.setText("");
            warranty.setText("");
        });
        typeBar.add(new JLabel("Show"));
        typeBar.add(filter);
        filter.addActionListener(e -> refresh());
        add(typeBar, BorderLayout.SOUTH);
        refresh();
    }

    private Product readForm() throws InvalidInputException {
        double cost = Double.parseDouble(buyPrice.getText().trim());
        if (!(cost > 0)) throw new InvalidInputException("Buying price must be more than 0");
        Product product = service.create((String) type.getSelectedItem(), id.getText(),
                name.getText(), Double.parseDouble(price.getText().trim()),
                Integer.parseInt(stock.getText().trim()));
        product.setBuyPrice(cost);
        return product;
    }

    private void addButton(JPanel panel, String text, Action action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
                refresh();
                JOptionPane.showMessageDialog(this, text + " successful");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(button);
    }

    private void refresh() {
        model.setRowCount(0);
        for (Product item : service.getAll()) {
            String shown = (String) filter.getSelectedItem();
            if (!"All".equals(shown) && !item.getType().equals(shown)) continue;
            String profit = item.getBuyPrice() > 0
                    ? String.valueOf(item.getPrice() - item.getBuyPrice()) : "-";
            model.addRow(new Object[]{item.getType(), item.getId(), item.getName(), item.getPrice(),
                    item.getStock(), item.getBuyPrice(), profit});
        }
    }
}