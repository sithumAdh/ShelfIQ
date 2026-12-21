
package com.shelfiq.ui;

import com.shelfiq.dao.SupplierDAO;
import com.shelfiq.model.Supplier;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SupplierManagementPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();

    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public SupplierManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadSuppliers();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Supplier Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton addButton = new JButton("+ Add Supplier");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);

        addButton.addActionListener(e -> showSupplierForm(null));

        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    // TABLE PANEL
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchSuppliers());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadSuppliers());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        String[] columns = {
            "Supplier ID",
            "Supplier Name",
            "Email",
            "Phone Number"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        supplierTable = new JTable(tableModel);
        supplierTable.setRowHeight(35);
        supplierTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(supplierTable);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedSupplier());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedSupplier());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        actions.add(editButton);
        actions.add(deleteButton);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // LOAD SUPPLIERS
    private void loadSuppliers() {

        try {
            displaySuppliers(supplierDAO.getAllSuppliers());
        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH SUPPLIERS
    private void searchSuppliers() {

        try {
            displaySuppliers(
                supplierDAO.searchSuppliers(
                    searchField.getText().trim()
                )
            );
        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY SUPPLIERS
    private void displaySuppliers(List<Supplier> suppliers) {

        tableModel.setRowCount(0);

        for (Supplier supplier : suppliers) {

            tableModel.addRow(new Object[] {
                supplier.getSupplierId(),
                supplier.getFullName(),
                supplier.getEmail(),
                supplier.getPhoneNumber()
            });
        }
    }

    // ADD / EDIT SUPPLIER FORM
    private void showSupplierForm(Supplier existingSupplier) {

        JTextField nameField = new JTextField(
            existingSupplier == null ? "" :
                existingSupplier.getFullName()
        );

        JTextField emailField = new JTextField(
            existingSupplier == null ? "" :
                existingSupplier.getEmail()
        );

        JTextField phoneField = new JTextField(
            existingSupplier == null ? "" :
                existingSupplier.getPhoneNumber()
        );

        JPasswordField passwordField = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Supplier Name:"));
        form.add(nameField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);

        if (existingSupplier == null) {
            form.add(new JLabel("Temporary Password:"));
            form.add(passwordField);
        }

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            existingSupplier == null
                ? "Add Supplier" : "Edit Supplier",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException(
                    "Supplier name and email are required."
                );
            }

            if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                throw new IllegalArgumentException(
                    "Enter a valid email address."
                );
            }

            Supplier supplier = new Supplier(
                existingSupplier == null
                    ? 0 : existingSupplier.getSupplierId(),
                name,
                email,
                phone
            );

            boolean success;

            if (existingSupplier == null) {

                String password = new String(
                    passwordField.getPassword()
                );

                if (password.isBlank()) {
                    throw new IllegalArgumentException(
                        "Temporary password is required."
                    );
                }

                success = supplierDAO.addSupplier(
                    supplier, password
                );

            } else {

                success = supplierDAO.updateSupplier(supplier);
            }

            if (success) {

                JOptionPane.showMessageDialog(
                    this,
                    "Supplier saved successfully!"
                );

                loadSuppliers();
            }

        } catch (IllegalArgumentException | SQLException e) {
            showError(e);
        }
    }

    // EDIT SELECTED SUPPLIER
    private void editSelectedSupplier() {

        int row = supplierTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a supplier first."
            );
            return;
        }

        int supplierId = (int) tableModel.getValueAt(row, 0);

        try {

            Supplier supplier =
                supplierDAO.getSupplierById(supplierId);

            if (supplier != null) {
                showSupplierForm(supplier);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DELETE SELECTED SUPPLIER
    private void deleteSelectedSupplier() {

        int row = supplierTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a supplier first."
            );
            return;
        }

        int supplierId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this supplier?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (supplierDAO.deleteSupplier(supplierId)) {

                JOptionPane.showMessageDialog(
                    this, "Supplier deleted successfully!"
                );

                loadSuppliers();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "This supplier may be linked to existing purchase orders. "
                + "Remove or retain those references before deleting.",
                "Cannot Delete Supplier",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Supplier Management Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
