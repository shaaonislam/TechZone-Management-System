package report;

import product.*;
import sale.SaleService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class ReportPanels {
    public static JPanel dashboard(ProductService products) throws IOException {
        List<String> sales = new SaleService().getAll();
        long low = products.getAll().stream().filter(p -> p.getStock() < 3).count();
        double revenue = 0;
        for (String line : sales) revenue += Double.parseDouble(line.split(",")[3]);

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.add(card("Total products: " + products.getAll().size()));
        panel.add(card("Total sales: " + sales.size()));
        panel.add(card("Low stock items: " + low));
        panel.add(card("Total revenue: " + revenue + " Tk"));
        return panel;
    }

    public static JPanel reports(ProductService products) throws IOException {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Customer", "Product", "Qty", "Total (Tk)", "Date", "Discount %"}, 0);
        double revenue = 0;
        for (String line : new SaleService().getAll()) {
            String[] sale = line.split(",");
            model.addRow(sale);
            revenue += Double.parseDouble(sale[3]);
        }
        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);

        StringBuilder low = new StringBuilder("Low stock: ");
        for (Product p : products.getAll()) {
            if (p.getStock() < 3) low.append(p.getName()).append(" (").append(p.getStock()).append(")  ");
        }

        JPanel bottom = new JPanel(new GridLayout(0, 1));
        bottom.add(new JLabel("Total sales: " + model.getRowCount() + "    Revenue: " + revenue + " Tk"));
        bottom.add(new JLabel(low.toString()));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private static JLabel card(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        return label;
    }
}