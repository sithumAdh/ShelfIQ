
package com.shelfiq.ui;

import com.shelfiq.dao.SupplierDAO;
import com.shelfiq.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SupplierPortalPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final User user;

    private JTable orderTable;
    private JTable itemTable;

    private DefaultTableModel orderModel;
    private DefaultTableModel itemModel;

    public SupplierPortalPanel(User user) {

        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(BorderFactory.createEmptyBorder(
            20, 20, 20, 20
        ));

        add(createHeader(), BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);

        loadOrders();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Supplier Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel welcome = new JLabel(
            "Welcome, " + user.getFullName()
        );

        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 5));
        heading.setOpaque(false);

        heading.add(title);
        heading.add(welcome);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        panel.add(heading, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createContent() {

        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        panel.setOpaque(false);

        String[] orderColumns = {
            "Order ID",
            "Order Date",
            "Expected Delivery",
            "Status",
            "Total Amount",
            "Items"
        };

        orderModel = new DefaultTableModel(
            orderColumns, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderModel);
        orderTable.setRowHeight(32);

        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedOrderItems();
            }
        });

        JPanel ordersPanel = createTableSection(
            "My Purchase Orders",
            orderTable
        );

        String[] itemColumns = {
            "Product Name",
            "SKU",
            "Quantity",
            "Unit Price",
            "Subtotal"
        };

        itemModel = new DefaultTableModel(
            itemColumns, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(itemModel);
        itemTable.setRowHeight(32);

        JPanel itemsPanel = createTableSection(
            "Selected Order Details",
            itemTable
        );

        panel.add(ordersPanel);
        panel.add(itemsPanel);

        return panel;
    }

    private JPanel createTableSection(
            String title, JTable table) {

        JPanel panel = new JPanel(new BorderLayout(5, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 230, 235)
            ),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
        );

        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private void loadOrders() {

        orderModel.setRowCount(0);
        itemModel.setRowCount(0);

        try {

            List<Object[]> orders =
                supplierDAO.getSupplierOrders(user.getUserId());

            for (Object[] order : orders) {
                orderModel.addRow(order);
            }

            if (!orders.isEmpty()) {
                orderTable.setRowSelectionInterval(0, 0);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadSelectedOrderItems() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        int orderId = (int) orderModel.getValueAt(row, 0);

        itemModel.setRowCount(0);

        try {

            List<Object[]> items =
                supplierDAO.getOrderItems(
                    orderId, user.getUserId()
                );

            for (Object[] item : items) {
                itemModel.addRow(item);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Supplier Portal Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

