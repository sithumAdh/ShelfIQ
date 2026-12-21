
package com.shelfiq.ui;

import com.shelfiq.dao.PurchaseOrderDAO;
import com.shelfiq.model.PurchaseOrder;
import com.shelfiq.model.PurchaseOrderItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderManagementPanel extends JPanel {

    private final PurchaseOrderDAO orderDAO = new PurchaseOrderDAO();

    private JTable orderTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public PurchaseOrderManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadOrders();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Purchase Order Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton addButton = new JButton("+ Create Purchase Order");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showOrderForm());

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
        searchButton.addActionListener(e -> searchOrders());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        String[] columns = {
            "Order ID",
            "Approved By",
            "Supplier ID",
            "Order Date",
            "Expected Delivery",
            "Status",
            "Total Amount"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(tableModel);
        orderTable.setRowHeight(35);
        orderTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(orderTable);

        JButton statusButton = new JButton("Update Status");
        statusButton.addActionListener(e -> updateSelectedStatus());

        JButton detailsButton = new JButton("View Items");
        detailsButton.addActionListener(e -> viewSelectedItems());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);

        actions.add(detailsButton);
        actions.add(statusButton);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // LOAD ORDERS
    private void loadOrders() {

        try {
            displayOrders(orderDAO.getAllOrders());
        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH ORDERS
    private void searchOrders() {

        try {
            displayOrders(
                orderDAO.searchOrders(searchField.getText().trim())
            );
        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY ORDERS
    private void displayOrders(List<PurchaseOrder> orders) {

        tableModel.setRowCount(0);

        for (PurchaseOrder order : orders) {

            tableModel.addRow(new Object[] {
                order.getPurchaseOrderId(),
                order.getApprovedBy(),
                order.getSupplierId(),
                order.getOrderDate(),
                order.getExpectedDeliveryDate(),
                order.getStatus(),
                order.getTotalAmount()
            });
        }
    }

    // CREATE PURCHASE ORDER
    private void showOrderForm() {

        JTextField approvedByField = new JTextField();
        JTextField supplierField = new JTextField();
        JTextField productField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField priceField = new JTextField();

        JTextField orderDateField = new JTextField(
            LocalDate.now().toString()
        );

        JTextField deliveryDateField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Approved By (User ID):"));
        form.add(approvedByField);

        form.add(new JLabel("Supplier ID (User ID):"));
        form.add(supplierField);

        form.add(new JLabel("Product ID:"));
        form.add(productField);

        form.add(new JLabel("Quantity Ordered:"));
        form.add(quantityField);

        form.add(new JLabel("Unit Price:"));
        form.add(priceField);

        form.add(new JLabel("Order Date (YYYY-MM-DD):"));
        form.add(orderDateField);

        form.add(new JLabel("Expected Delivery (YYYY-MM-DD):"));
        form.add(deliveryDateField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Create Purchase Order",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int approvedBy = Integer.parseInt(
                approvedByField.getText().trim()
            );

            int supplierId = Integer.parseInt(
                supplierField.getText().trim()
            );

            int productId = Integer.parseInt(
                productField.getText().trim()
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            BigDecimal unitPrice = new BigDecimal(
                priceField.getText().trim()
            );

            Date orderDate = Date.valueOf(
                orderDateField.getText().trim()
            );

            String deliveryText = deliveryDateField.getText().trim();

            Date deliveryDate = deliveryText.isEmpty()
                ? null
                : Date.valueOf(deliveryText);

            if (approvedBy <= 0 || supplierId <= 0 ||
                productId <= 0 || quantity <= 0 ||
                unitPrice.signum() < 0) {

                throw new IllegalArgumentException(
                    "Please enter valid IDs, quantity and price."
                );
            }

            if (deliveryDate != null &&
                deliveryDate.before(orderDate)) {

                throw new IllegalArgumentException(
                    "Expected delivery cannot be before order date."
                );
            }

            BigDecimal total = unitPrice.multiply(
                BigDecimal.valueOf(quantity)
            );

            PurchaseOrder order = new PurchaseOrder(
                0,
                approvedBy,
                supplierId,
                orderDate,
                deliveryDate,
                "Pending",
                total
            );

            List<PurchaseOrderItem> items = new ArrayList<>();

            items.add(new PurchaseOrderItem(
                0,
                0,
                productId,
                quantity,
                unitPrice
            ));

            if (orderDAO.addPurchaseOrder(order, items)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Purchase order created successfully!"
                );

                loadOrders();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException | SQLException e) {

            showError(e);
        }
    }

    // UPDATE ORDER STATUS
    private void updateSelectedStatus() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a purchase order first."
            );
            return;
        }

        int orderId = (int) tableModel.getValueAt(row, 0);

        String[] statuses = {
            "Pending",
            "Approved",
            "Ordered",
            "Received",
            "Cancelled"
        };

        String status = (String) JOptionPane.showInputDialog(
            this,
            "Select new order status:",
            "Update Purchase Order",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            tableModel.getValueAt(row, 5)
        );

        if (status == null) {
            return;
        }

        try {

            if (orderDAO.updateOrderStatus(orderId, status)) {

                JOptionPane.showMessageDialog(
                    this, "Purchase order status updated!"
                );

                loadOrders();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // VIEW ORDER ITEMS
    private void viewSelectedItems() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a purchase order first."
            );
            return;
        }

        int orderId = (int) tableModel.getValueAt(row, 0);

        try {

            List<PurchaseOrderItem> items =
                orderDAO.getOrderItems(orderId);

            StringBuilder details = new StringBuilder();

            for (PurchaseOrderItem item : items) {

                details.append("Product ID: ")
                    .append(item.getProductId())
                    .append("\nQuantity: ")
                    .append(item.getQuantityOrdered())
                    .append("\nUnit Price: ")
                    .append(item.getUnitPrice())
                    .append("\n-------------------------\n");
            }

            JOptionPane.showMessageDialog(
                this,
                details.length() == 0 ? "No items found." : details.toString(),
                "Purchase Order Items",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Purchase Order Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
