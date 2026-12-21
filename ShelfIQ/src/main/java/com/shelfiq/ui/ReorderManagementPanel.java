
package com.shelfiq.ui;

import com.shelfiq.dao.ReorderDAO;
import com.shelfiq.model.ReorderRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReorderManagementPanel extends JPanel {

    private final ReorderDAO reorderDAO = new ReorderDAO();

    private JTable reorderTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;

    public ReorderManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadRecords();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Reorder Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
            "Monitor stock levels and calculate reorder requirements."
        );
        subtitle.setForeground(Color.GRAY);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);

        JButton calculateButton = new JButton("Recalculate & Save");
        calculateButton.setBackground(new Color(20, 160, 145));
        calculateButton.setForeground(Color.WHITE);

        calculateButton.addActionListener(e -> recalculate());

        panel.add(heading, BorderLayout.WEST);
        panel.add(calculateButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        filterBox = new JComboBox<>(new String[] {
            "All Products",
            "Reorder Required"
        });

        filterBox.addActionListener(e -> applyFilter());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> applyFilter());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(new JLabel("Filter:"));
        toolbar.add(filterBox);
        toolbar.add(refreshButton);

        String[] columns = {
            "Product ID",
            "SKU",
            "Product Name",
            "ADS",
            "Std Deviation",
            "Z-Score",
            "Lead Time",
            "Safety Stock",
            "Reorder Point",
            "Current Stock",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        reorderTable = new JTable(tableModel);
        reorderTable.setRowHeight(35);
        reorderTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(reorderTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD ALL RECORDS
    private void loadRecords() {

        try {
            displayRecords(reorderDAO.getAllReorderRecords());
        } catch (SQLException e) {
            showError(e);
        }
    }

    // APPLY FILTER
    private void applyFilter() {

        try {

            String selected = (String) filterBox.getSelectedItem();

            if ("Reorder Required".equals(selected)) {

                displayRecords(
                    reorderDAO.getProductsRequiringReorder()
                );

            } else {

                displayRecords(
                    reorderDAO.getAllReorderRecords()
                );
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY RECORDS
    private void displayRecords(List<ReorderRecord> records) {

        tableModel.setRowCount(0);

        for (ReorderRecord record : records) {

            String status = record.isReorderRequired()
                ? "REORDER REQUIRED"
                : "SUFFICIENT STOCK";

            tableModel.addRow(new Object[] {
                record.getProductId(),
                record.getSku(),
                record.getProductName(),
                record.getAverageDailySales(),
                record.getStandardDeviationSales(),
                record.getServiceLevelFactor(),
                record.getLeadTimeDays(),
                record.getSafetyStock(),
                record.getReorderPoint(),
                record.getCurrentStock(),
                status
            });
        }
    }

    // RECALCULATE AND SAVE
    private void recalculate() {

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Recalculate and save safety stock and reorder points?",
            "Confirm Calculation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            reorderDAO.updateAllReorderCalculations();

            JOptionPane.showMessageDialog(
                this,
                "Reorder calculations updated successfully!"
            );

            applyFilter();

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Reorder Management Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
