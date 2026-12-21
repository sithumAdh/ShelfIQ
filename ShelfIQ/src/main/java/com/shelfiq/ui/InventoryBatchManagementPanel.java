
package com.shelfiq.ui;

import com.shelfiq.dao.InventoryBatchDAO;
import com.shelfiq.model.InventoryBatch;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class InventoryBatchManagementPanel extends JPanel {

    private final InventoryBatchDAO batchDAO = new InventoryBatchDAO();

    private JTable batchTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public InventoryBatchManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadBatches();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Inventory Batch Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton addButton = new JButton("+ Add Batch");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);

        addButton.addActionListener(e -> showBatchForm(null));

        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 35));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchBatches());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadBatches());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        String[] columns = {
            "Batch ID",
            "Product ID",
            "Recorded By",
            "Quantity Received",
            "Current Quantity",
            "Received Date",
            "Expiry Date",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        batchTable = new JTable(tableModel);
        batchTable.setRowHeight(35);
        batchTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(batchTable);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedBatch());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedBatch());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(editButton);
        actions.add(deleteButton);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // LOAD ALL BATCHES
    public void loadBatches() {

        try {
            displayBatches(batchDAO.getAllBatches());
        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH BATCHES
    private void searchBatches() {

        try {
            displayBatches(
                batchDAO.searchBatches(searchField.getText().trim())
            );
        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY BATCHES
    private void displayBatches(List<InventoryBatch> batches) {

        tableModel.setRowCount(0);

        for (InventoryBatch batch : batches) {

            tableModel.addRow(new Object[] {
                batch.getBatchId(),
                batch.getProductId(),
                batch.getRecordedBy(),
                batch.getQuantityReceived(),
                batch.getCurrentQuantity(),
                batch.getReceivedDate(),
                batch.getExpiryDate(),
                batch.getBatchStatus()
            });
        }
    }

    // ADD / EDIT FORM
    private void showBatchForm(InventoryBatch existingBatch) {

        JTextField productField = new JTextField(
            existingBatch == null ? "" :
                String.valueOf(existingBatch.getProductId())
        );

        JTextField recordedByField = new JTextField(
            existingBatch == null ? "" :
                String.valueOf(existingBatch.getRecordedBy())
        );

        JTextField receivedQuantityField = new JTextField(
            existingBatch == null ? "" :
                String.valueOf(existingBatch.getQuantityReceived())
        );

        JTextField currentQuantityField = new JTextField(
            existingBatch == null ? "" :
                String.valueOf(existingBatch.getCurrentQuantity())
        );

        JTextField receivedDateField = new JTextField(
            existingBatch == null ? LocalDate.now().toString() :
                existingBatch.getReceivedDate().toString()
        );

        JTextField expiryDateField = new JTextField(
            existingBatch == null ? "" :
                existingBatch.getExpiryDate().toString()
        );

        String[] statuses = {
            "Available", "Expired", "Depleted", "Inactive"
        };

        JComboBox<String> statusField = new JComboBox<>(statuses);

        if (existingBatch != null) {
            statusField.setSelectedItem(existingBatch.getBatchStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Product ID:"));
        form.add(productField);

        form.add(new JLabel("Recorded By (User ID):"));
        form.add(recordedByField);

        form.add(new JLabel("Quantity Received:"));
        form.add(receivedQuantityField);

        form.add(new JLabel("Current Quantity:"));
        form.add(currentQuantityField);

        form.add(new JLabel("Received Date (YYYY-MM-DD):"));
        form.add(receivedDateField);

        form.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        form.add(expiryDateField);

        form.add(new JLabel("Batch Status:"));
        form.add(statusField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            existingBatch == null ? "Add Inventory Batch" : "Edit Inventory Batch",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int productId = Integer.parseInt(productField.getText().trim());
            int recordedBy = Integer.parseInt(recordedByField.getText().trim());

            int receivedQuantity = Integer.parseInt(
                receivedQuantityField.getText().trim()
            );

            int currentQuantity = Integer.parseInt(
                currentQuantityField.getText().trim()
            );

            Date receivedDate = Date.valueOf(
                receivedDateField.getText().trim()
            );

            Date expiryDate = Date.valueOf(
                expiryDateField.getText().trim()
            );

            String status = (String) statusField.getSelectedItem();

            if (productId <= 0 || recordedBy <= 0 ||
                receivedQuantity <= 0 || currentQuantity < 0 ||
                currentQuantity > receivedQuantity) {

                throw new IllegalArgumentException(
                    "Please enter valid IDs and quantities. "
                    + "Current quantity cannot exceed received quantity."
                );
            }

            if (expiryDate.before(receivedDate)) {
                throw new IllegalArgumentException(
                    "Expiry date cannot be before received date."
                );
            }

            InventoryBatch batch = new InventoryBatch(
                existingBatch == null ? 0 : existingBatch.getBatchId(),
                productId,
                recordedBy,
                receivedQuantity,
                currentQuantity,
                receivedDate,
                expiryDate,
                status
            );

            boolean success;

            if (existingBatch == null) {
                success = batchDAO.addBatch(batch);
            } else {
                success = batchDAO.updateBatch(batch);
            }

            if (success) {
                JOptionPane.showMessageDialog(
                    this, "Inventory batch saved successfully!"
                );
                loadBatches();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException | SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // EDIT SELECTED BATCH
    private void editSelectedBatch() {

        int row = batchTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a batch first.");
            return;
        }

        int batchId = (int) tableModel.getValueAt(row, 0);

        try {

            InventoryBatch batch = batchDAO.getBatchById(batchId);

            if (batch != null) {
                showBatchForm(batch);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DELETE SELECTED BATCH
    private void deleteSelectedBatch() {

        int row = batchTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a batch first.");
            return;
        }

        int batchId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this batch?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (batchDAO.deleteBatch(batchId)) {

                JOptionPane.showMessageDialog(
                    this, "Batch deleted successfully!"
                );

                loadBatches();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
