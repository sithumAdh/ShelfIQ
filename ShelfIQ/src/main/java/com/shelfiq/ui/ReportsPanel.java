
package com.shelfiq.ui;

import com.shelfiq.dao.ReportsDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final ReportsDAO reportsDAO = new ReportsDAO();

    private JLabel revenueLabel;
    private JLabel unitsLabel;
    private JLabel lowStockLabel;
    private JLabel expiringLabel;

    private JTable lowStockTable;
    private JTable expiringTable;
    private JTable monthlyTable;

    public ReportsPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(BorderFactory.createEmptyBorder(
            20, 20, 20, 20
        ));

        add(createHeader(), BorderLayout.NORTH);
        add(createReportContent(), BorderLayout.CENTER);

        loadReports();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.addActionListener(e -> loadReports());

        panel.add(title, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createReportContent() {

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 4, 12, 12)
        );

        summaryPanel.setOpaque(false);

        revenueLabel = new JLabel("Loading...");
        unitsLabel = new JLabel("Loading...");
        lowStockLabel = new JLabel("Loading...");
        expiringLabel = new JLabel("Loading...");

        summaryPanel.add(createSummaryCard(
            "Total Revenue", revenueLabel
        ));

        summaryPanel.add(createSummaryCard(
            "Units Sold", unitsLabel
        ));

        summaryPanel.add(createSummaryCard(
            "Low Stock Products", lowStockLabel
        ));

        summaryPanel.add(createSummaryCard(
            "Expiring Batches", expiringLabel
        ));

        JTabbedPane tabs = new JTabbedPane();

        lowStockTable = createTable(new String[] {
            "Product ID", "Product Name",
            "Current Stock", "Reorder Point"
        });

        expiringTable = createTable(new String[] {
            "Batch ID", "Product Name",
            "Quantity", "Expiry Date", "Days Remaining"
        });

        monthlyTable = createTable(new String[] {
            "Month", "Units Sold", "Revenue"
        });

        tabs.addTab("Low Stock", new JScrollPane(lowStockTable));
        tabs.addTab("Expiring Inventory", new JScrollPane(expiringTable));
        tabs.addTab("Monthly Sales", new JScrollPane(monthlyTable));

        panel.add(summaryPanel, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSummaryCard(
            String title,
            JLabel valueLabel) {

        JPanel card = new JPanel(new BorderLayout(5, 10));

        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(225, 230, 235)
            ),
            BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel heading = new JLabel(title);
        heading.setForeground(Color.GRAY);
        heading.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        valueLabel.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        valueLabel.setForeground(new Color(20, 130, 120));

        card.add(heading, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JTable createTable(String[] columns) {

        DefaultTableModel model =
            new DefaultTableModel(columns, 0) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        return table;
    }

    private void loadReports() {

        try {

            BigDecimal revenue =
                reportsDAO.getTotalRevenue();

            int units =
                reportsDAO.getTotalUnitsSold();

            List<Object[]> lowStock =
                reportsDAO.getLowStockProducts();

            List<Object[]> expiring =
                reportsDAO.getExpiringInventory();

            List<Object[]> monthly =
                reportsDAO.getMonthlySales();

            revenueLabel.setText(
                "Rs. " + revenue.toPlainString()
            );

            unitsLabel.setText(String.valueOf(units));

            lowStockLabel.setText(
                String.valueOf(lowStock.size())
            );

            expiringLabel.setText(
                String.valueOf(expiring.size())
            );

            populateTable(lowStockTable, lowStock);
            populateTable(expiringTable, expiring);
            populateTable(monthlyTable, monthly);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Reports Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void populateTable(
            JTable table,
            List<Object[]> rows) {

        DefaultTableModel model =
            (DefaultTableModel) table.getModel();

        model.setRowCount(0);

        for (Object[] row : rows) {
            model.addRow(row);
        }
    }
}
