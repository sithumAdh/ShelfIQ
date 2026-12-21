
package com.shelfiq.ui;

import com.shelfiq.dao.GoodsReceivingDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.shelfiq.database.DBConnection;

public class GoodsReceivingPanel extends JPanel {

    private final GoodsReceivingDAO receivingDAO =
            new GoodsReceivingDAO();

    private JTable orderTable;
    private DefaultTableModel tableModel;

    public GoodsReceivingPanel() {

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

        JLabel title = new JLabel("Goods Receiving");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Receive supplier orders and update inventory batches."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JButton receiveButton = new JButton("Receive Selected Order");
        receiveButton.setBackground(new Color(20, 160, 145));
        receiveButton.setForeground(Color.WHITE);

        receiveButton.addActionListener(e -> receiveSelectedOrder());

        panel.add(heading, BorderLayout.WEST);
        panel.add(receiveButton, BorderLayout.EAST);

        return panel;
    }

    // TABLE
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadOrders());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);
        toolbar.add(refreshButton);

        String[] columns = {
            "Order ID",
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

        JScrollPane scrollPane = new JScrollPane(orderTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD RECEIVABLE ORDERS
    private void loadOrders() {

        tableModel.setRowCount(0);

        String sql = """
            SELECT PurchaseOrderID, SupplierID, OrderDate,
                   ExpectedDeliveryDate, Status, TotalAmount
            FROM purchaseorder
            WHERE Status IN ('Pending', 'Approved', 'Ordered')
            ORDER BY OrderDate DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                tableModel.addRow(new Object[] {
                    rs.getInt("PurchaseOrderID"),
                    rs.getInt("SupplierID"),
                    rs.getDate("OrderDate"),
                    rs.getDate("ExpectedDeliveryDate"),
                    rs.getString("Status"),
                    rs.getBigDecimal("TotalAmount")
                });
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // RECEIVE SELECTED ORDER
    private void receiveSelectedOrder() {

        int row = orderTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a purchase order first."
            );
            return;
        }

        int orderId = (int) tableModel.getValueAt(row, 0);

        JTextField userField = new JTextField();

        JTextField receivedDateField = new JTextField(
            LocalDate.now().toString()
        );

        JTextField expiryDateField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Recorded By (User ID):"));
        form.add(userField);

        form.add(new JLabel("Received Date (YYYY-MM-DD):"));
        form.add(receivedDateField);

        form.add(new JLabel("Expiry Date (YYYY-MM-DD):"));
        form.add(expiryDateField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Receive Purchase Order #" + orderId,
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int recordedBy = Integer.parseInt(
                userField.getText().trim()
            );

            Date receivedDate = Date.valueOf(
                receivedDateField.getText().trim()
            );

            Date expiryDate = Date.valueOf(
                expiryDateField.getText().trim()
            );

            if (recordedBy <= 0) {
                throw new IllegalArgumentException(
                    "Invalid user ID."
                );
            }

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Receive all items in purchase order #"
                + orderId + " and create inventory batches?",
                "Confirm Goods Receiving",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = receivingDAO.receiveOrder(
                orderId,
                recordedBy,
                receivedDate,
                expiryDate
            );

            if (success) {

                JOptionPane.showMessageDialog(
                    this,
                    "Goods received successfully!\n"
                    + "Inventory batches created and order updated."
                );

                loadOrders();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid User ID.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException | SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Goods Receiving Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
