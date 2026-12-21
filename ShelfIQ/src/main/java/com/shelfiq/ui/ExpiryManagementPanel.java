
package com.shelfiq.ui;

import com.shelfiq.dao.ExpiryDAO;
import com.shelfiq.model.ExpiryRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ExpiryManagementPanel extends JPanel {

    private final ExpiryDAO expiryDAO = new ExpiryDAO();

    private JTable expiryTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;

    public ExpiryManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadAllRecords();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Expiry Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Monitor expired and upcoming inventory batches."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> applyFilter());

        panel.add(heading, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }

    // TABLE PANEL
    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        filterBox = new JComboBox<>(new String[] {
            "All Batches",
            "Expired",
            "Expiring Within 7 Days"
        });

        filterBox.addActionListener(e -> applyFilter());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(new JLabel("Filter:"));
        toolbar.add(filterBox);

        String[] columns = {
            "Batch ID",
            "Product ID",
            "Product Name",
            "SKU",
            "Current Quantity",
            "Expiry Date",
            "Days to Expiry",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        expiryTable = new JTable(tableModel);
        expiryTable.setRowHeight(35);
        expiryTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(expiryTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD ALL RECORDS
    private void loadAllRecords() {

        try {
            displayRecords(expiryDAO.getAllExpiryRecords());

        } catch (SQLException e) {
            showError(e);
        }
    }

    // APPLY SELECTED FILTER
    private void applyFilter() {

        try {

            String selected = (String) filterBox.getSelectedItem();

            if ("Expired".equals(selected)) {

                displayRecords(expiryDAO.getExpiredBatches());

            } else if ("Expiring Within 7 Days".equals(selected)) {

                displayRecords(expiryDAO.getExpiringSoon());

            } else {

                displayRecords(expiryDAO.getAllExpiryRecords());
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY RECORDS
    private void displayRecords(List<ExpiryRecord> records) {

        tableModel.setRowCount(0);

        for (ExpiryRecord record : records) {

            long days = record.getDaysToExpiry();

            String status;

            if (days < 0) {
                status = "EXPIRED";
            } else if (days == 0) {
                status = "EXPIRES TODAY";
            } else if (days <= 7) {
                status = "EXPIRING SOON";
            } else {
                status = "SAFE";
            }

            tableModel.addRow(new Object[] {
                record.getBatchId(),
                record.getProductId(),
                record.getProductName(),
                record.getSku(),
                record.getCurrentQuantity(),
                record.getExpiryDate(),
                days,
                status
            });
        }
    }

    // ERROR MESSAGE
    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Expiry Management Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
