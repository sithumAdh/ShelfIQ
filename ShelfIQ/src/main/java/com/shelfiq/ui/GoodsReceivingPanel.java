
package com.shelfiq.ui;

import com.shelfiq.dao.GoodsReceivingDAO;
import com.shelfiq.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class GoodsReceivingPanel extends JPanel {

    private final GoodsReceivingDAO receivingDAO =
        new GoodsReceivingDAO();

    private final User user;

    private JTable orderTable;
    private DefaultTableModel tableModel;

    public GoodsReceivingPanel(User user) {

        this.user = user;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadOrders();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Goods Receiving");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Receive approved orders and update inventory batches."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JButton receiveButton =
            new JButton("Receive Selected Order");

        receiveButton.setBackground(new Color(20, 160, 145));
        receiveButton.setForeground(Color.WHITE);

        receiveButton.addActionListener(
            e -> receiveSelectedOrder()
        );

        panel.add(heading, BorderLayout.WEST);
        panel.add(receiveButton, BorderLayout.EAST);

        return panel;
    }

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

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        return panel;
    }

    // LOAD RECEIVABLE ORDERS
    private void loadOrders() {

        tableModel.setRowCount(0);

        try {

            List<Object[]> orders =
                receivingDAO.getReceivableOrders(user);

            for (Object[] order : orders) {
                tableModel.addRow(order);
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

        JTextField receivedDateField = new JTextField(
            LocalDate.now().toString()
        );

        JTextField expiryDateField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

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

            Date receivedDate = Date.valueOf(
                receivedDateField.getText().trim()
            );

            Date expiryDate = Date.valueOf(
                expiryDateField.getText().trim()
            );

            if (expiryDate.before(receivedDate)) {
                throw new IllegalArgumentException(
                    "Expiry date cannot be before received date."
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
                receivedDate,
                expiryDate,
                user
            );

            if (success) {

                JOptionPane.showMessageDialog(
                    this,
                    "Goods received successfully!\n"
                    + "Inventory batches created and order updated."
                );

                loadOrders();
            }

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
