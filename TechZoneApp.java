import customer.*;
import employee.*;
import product.*;
import report.ReportPanels;
import sale.SalesPanel;
import javax.swing.*;
import java.awt.*;

public class TechZoneApp extends JFrame {
    private final JPanel content = new JPanel(new BorderLayout());

    public TechZoneApp() {
        super("TechZone Computer Shop Management System");
        JPanel sidebar = new JPanel(new GridLayout(10, 1, 0, 6));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (String page : new String[]{"Dashboard", "Products", "Customers", "Employees", "Sales", "Reports"}) {
            JButton button = new JButton(page);
            button.addActionListener(e -> showPage(page));
            sidebar.add(button);
        }

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        showPage("Dashboard");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void showPage(String page) {
        try {
            JPanel panel = switch (page) {
                case "Products" -> new ProductPanel(new ProductService());
                case "Customers" -> new CustomerPanel(new CustomerService());
                case "Employees" -> new EmployeePanel(new EmployeeService());
                case "Sales" -> new SalesPanel(new ProductService(), new CustomerService());
                case "Reports" -> ReportPanels.reports(new ProductService());
                default -> ReportPanels.dashboard(new ProductService());
            };
            content.removeAll();
            content.add(panel);
            content.revalidate();
            content.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Load error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TechZoneApp().setVisible(true));
    }
}