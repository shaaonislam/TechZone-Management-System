package customer;

import exception.InvalidInputException;
import product.*;
import sale.Receipt;
import sale.SaleService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class CustomerPanel extends JPanel {
    private final CustomerService service;
    private final JTextField id = new JTextField(), name = new JTextField(), phone = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone"}, 0);
    private final JTable table = new JTable(model);
    private final DefaultTableModel history = new DefaultTableModel(
            new String[]{"Date", "Product", "Qty", "Discount %", "Total (Tk)"}, 0);
    private final JLabel spent = new JLabel("Select a customer, then click a purchase for the receipt");
    // invoice number of each history row
    private final ArrayList<Integer> invoices = new ArrayList<>();

    private interface Action { void run() throws Exception; }

    public CustomerPanel(CustomerService service) {
        super(new BorderLayout(10, 10));
        this.service = service;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Customer code"));
        form.add(id);
        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Phone"));
        form.add(phone);

        JPanel buttons = new JPanel();
        addButton(buttons, "Update", () -> service.update(readForm()));
        addButton(buttons, "Delete", () -> service.delete(id.getText().trim()));

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.setDefaultEditor(Object.class, null);

        JTable historyTable = new JTable(history);
        historyTable.setDefaultEditor(Object.class, null);
        historyTable.getSelectionModel().addListSelectionListener(e -> {
            int row = historyTable.getSelectedRow();
            if (e.getValueIsAdjusting() || row < 0) return;
            Receipt.show(this, invoices.get(row));
            historyTable.clearSelection();
        });
        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setPreferredSize(new Dimension(0, 180));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(spent, BorderLayout.NORTH);
        bottom.add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            id.setText(model.getValueAt(row, 0).toString());
            name.setText(model.getValueAt(row, 1).toString());
            phone.setText(model.getValueAt(row, 2).toString());
            showHistory(id.getText());
        });
        refresh();
    }

    private void showHistory(String customerId) {
        history.setRowCount(0);
        invoices.clear();
        double total = 0;
        try {
            ProductService products = new ProductService();
            int number = 0;
            for (String line : new SaleService().getAll()) {
                number++;
                String[] sale = line.split(",");
                if (!sale[0].equals(customerId)) continue;
                String productName = sale[1];
                for (Product p : products.getAll()) {
                    if (p.getId().equals(sale[1])) productName = p.getName();
                }
                String percent = sale.length > 5 ? sale[5] : "0";
                history.addRow(new Object[]{sale[4], productName, sale[2], percent, sale[3]});
                total += Double.parseDouble(sale[3]);
                invoices.add(number);
            }
            spent.setText("Purchases: " + history.getRowCount() + "    Total spent: " + total + " Tk");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load history: " + ex.getMessage());
        }
    }

    private Customer readForm() throws InvalidInputException {
        return new Customer(id.getText(), name.getText(), phone.getText().trim());
    }

    private void addButton(JPanel panel, String text, Action action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
                refresh();
                JOptionPane.showMessageDialog(this, text + " successful");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(button);
    }

    private void refresh() {
        model.setRowCount(0);
        for (Customer c : service.getAll()) model.addRow(c.toFileString().split(","));
    }
}