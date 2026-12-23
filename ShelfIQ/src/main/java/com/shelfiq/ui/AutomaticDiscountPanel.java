
package com.shelfiq.ui;

import com.shelfiq.dao.AutomaticDiscountDAO;
import com.shelfiq.model.DiscountedBatch;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class AutomaticDiscountPanel extends JPanel {

    private final AutomaticDiscountDAO discountDAO =
            new AutomaticDiscountDAO();

    private JTable discountTable;
    private DefaultTableModel tableModel;

    public AutomaticDiscountPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadDiscounts();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Automatic Expiry Discounts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDiscounts());

        panel.add(title, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    // TABLE
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] columns = {
            "Batch ID",
            "Product",
            "SKU",
            "Category",
            "Quantity",
            "Expiry Date",
            "Days Remaining",
            "Original Price",
            "Discount %",
            "Discounted Price"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        discountTable = new JTable(tableModel);
        discountTable.setRowHeight(35);
        discountTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        discountTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        discountTable.setPreferredScrollableViewportSize(
            new Dimension(1100, 450)
        );

        JScrollPane scrollPane = new JScrollPane(discountTable);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD DISCOUNTS
    private void loadDiscounts() {

        tableModel.setRowCount(0);

        try {

            List<DiscountedBatch> batches =
                discountDAO.getDiscountedBatches();

            for (DiscountedBatch batch : batches) {

                tableModel.addRow(new Object[] {
                    batch.getBatchId(),
                    batch.getProductName(),
                    batch.getSku(),
                    batch.getCategoryName(),
                    batch.getCurrentQuantity(),
                    batch.getExpiryDate(),
                    batch.getDaysToExpiry(),
                    formatPrice(batch.getOriginalPrice()),
                    batch.getDiscountPercentage() + "%",
                    formatPrice(batch.getDiscountedPrice())
                });
            }

            if (batches.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "No inventory batches currently qualify "
                    + "for expiry discounts."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Discount Loading Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String formatPrice(BigDecimal amount) {
        return amount.setScale(2,
            java.math.RoundingMode.HALF_UP).toString();
    }
}
