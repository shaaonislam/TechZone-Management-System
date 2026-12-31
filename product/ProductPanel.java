package product;

import exception.InvalidInputException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductPanel extends JPanel {
    private final ProductService service;
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Laptop", "Component"});
    private final JTextField id = new JTextField(), name = new JTextField(),
            price = new JTextField(), stock = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Type", "ID", "Name", "Price", "Stock"}, 0);
    private final JTable table = new JTable(model);

    public ProductPanel(ProductService service) {
        super(new BorderLayout(10, 10));
        this.service = service;
        layoutScreen(new String[]{"Type", "ID", "Name", "Price", "Stock"},
                new JComponent[]{type, id, name, price, stock});
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            type.setSelectedItem(model.getValueAt(row, 0));
            id.setText(model.getValueAt(row, 1).toString());
            name.setText(model.getValueAt(row, 2).toString());
            price.setText(model.getValueAt(row, 3).toString());
            stock.setText(model.getValueAt(row, 4).toString());
        });
        refresh();
    }

    private Product readForm() throws InvalidInputException {
        return ProductService.create((String) type.getSelectedItem(), id.getText(), name.getText(),
                Double.parseDouble(price.getText().trim()),
                Integer.parseInt(stock.getText().trim()));
    }

    private interface Action { void run() throws Exception; }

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

    private void layoutScreen(String[] labels, JComponent[] inputs) {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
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
    }

    private void refresh() {
        model.setRowCount(0);
        for (Product item : service.getAll()) model.addRow(item.toFileString().split(","));
    }
}
