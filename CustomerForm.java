package hostlink;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.*;

public class CustomerForm extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField idField = new JTextField(12);
    private JTextField nameField = new JTextField(18);
    private JTextField phoneField = new JTextField(14);
    private DefaultTableModel model;
    private JTable table;

    public CustomerForm() {
        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Customer Information"));
        form.add(new JLabel("Customer ID:")); form.add(idField);
        form.add(new JLabel("Customer Name:")); form.add(nameField);
        form.add(new JLabel("Phone:")); form.add(phoneField);

        JButton addButton = new JButton("Add Customer");
        JButton updateButton = new JButton("Update Customer");
        JButton deleteButton = new JButton("Delete Customer");
        JPanel buttons = new JPanel();
        buttons.add(addButton); buttons.add(updateButton); buttons.add(deleteButton);

        model = new DefaultTableModel(new String[] {"Customer ID", "Name", "Phone"}, 0);
        table = new JTable(model);
        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER); top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addButton.addActionListener(new AddCustomerHandler());
        updateButton.addActionListener(new UpdateCustomerHandler());
        deleteButton.addActionListener(new DeleteCustomerHandler());
        table.getSelectionModel().addListSelectionListener(new CustomerSelectionHandler());
        refreshData();
    }

    public void refreshData() {
        model.setRowCount(0);
        for (Customer c : DataStore.getCustomers()) {
            model.addRow(new Object[] {c.getCustomerId(), c.getName(), c.getPhone()});
        }
    }

    private boolean validInput() {
        if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty() ||
            phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all customer fields.");
            return false;
        }
        return true;
    }

    private class CustomerSelectionHandler implements ListSelectionListener {
        public void valueChanged(ListSelectionEvent event) {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                idField.setText(model.getValueAt(row, 0).toString());
                nameField.setText(model.getValueAt(row, 1).toString());
                phoneField.setText(model.getValueAt(row, 2).toString());
                idField.setEditable(false);
            }
        }
    }

    private class AddCustomerHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            if (!validInput()) return;
            if (DataStore.findCustomer(idField.getText().trim()) != null) {
                JOptionPane.showMessageDialog(CustomerForm.this, "Customer ID already exists.");
                return;
            }
            DataStore.getCustomers().add(new Customer(idField.getText().trim(),
                nameField.getText().trim(), phoneField.getText().trim()));
            DataStore.saveCustomers();
            refreshData();
            clearFields();
        }
    }

    private class UpdateCustomerHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            if (!validInput()) return;
            Customer old = DataStore.findCustomer(idField.getText().trim());
            if (old == null) {
                JOptionPane.showMessageDialog(CustomerForm.this, "Select an existing customer.");
                return;
            }
            for (int i = 0; i < DataStore.getCustomers().size(); i++) {
                if (DataStore.getCustomers().get(i).getCustomerId().equalsIgnoreCase(old.getCustomerId())) {
                    DataStore.getCustomers().set(i, new Customer(old.getCustomerId(),
                        nameField.getText().trim(), phoneField.getText().trim()));
                    break;
                }
            }
            DataStore.saveCustomers();
            refreshData();
            clearFields();
        }
    }

    private class DeleteCustomerHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(CustomerForm.this, "Select a customer first.");
                return;
            }
            for (Booking b : DataStore.getBookings()) {
                if (b.getCustomerId().equalsIgnoreCase(id) &&
                    (b.getStatus() == BookingStatus.BOOKED || b.getStatus() == BookingStatus.OCCUPIED)) {
                    JOptionPane.showMessageDialog(CustomerForm.this, "This customer has an active booking.");
                    return;
                }
            }
            Customer c = DataStore.findCustomer(id);
            if (c != null) DataStore.getCustomers().remove(c);
            DataStore.saveCustomers();
            refreshData();
            clearFields();
        }
    }

    private void clearFields() {
        idField.setText(""); nameField.setText(""); phoneField.setText("");
        idField.setEditable(true); table.clearSelection();
    }
}