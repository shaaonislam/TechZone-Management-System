package employee;

import exception.InvalidInputException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EmployeePanel extends JPanel {
    private final EmployeeService service;
    private final JTextField id = new JTextField(), name = new JTextField(),
            role = new JTextField(), salary = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Role", "Salary"}, 0);
    private final JTable table = new JTable(model);

    private interface Action { void run() throws Exception; }

    public EmployeePanel(EmployeeService service) {
        super(new BorderLayout(10, 10));
        this.service = service;

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        String[] labels = {"ID", "Name", "Role", "Salary"};
        JTextField[] inputs = {id, name, role, salary};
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
            for (int i = 0; i < inputs.length; i++) {
                inputs[i].setText(model.getValueAt(row, i).toString());
            }
        });
        refresh();
    }

    private Employee readForm() throws InvalidInputException {
        return new Employee(id.getText(), name.getText(), role.getText(),
                Double.parseDouble(salary.getText().trim()));
    }

    private void addButton(JPanel panel, String text, Action action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
                refresh();
                JOptionPane.showMessageDialog(this, text + " successful");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Salary must be a number");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        panel.add(button);
    }

    private void refresh() {
        model.setRowCount(0);
        for (Employee e : service.getAll()) model.addRow(e.toFileString().split(","));
    }
}