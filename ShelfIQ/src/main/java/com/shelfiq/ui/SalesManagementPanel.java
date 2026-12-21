
package com.shelfiq.ui;

import com.shelfiq.dao.SalesDAO;
import com.shelfiq.model.SalesTransaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class SalesManagementPanel extends JPanel {

    private final SalesDAO salesDAO = new SalesDAO();

    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel revenueLabel;

    public SalesManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadSales();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Sales Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        revenueLabel = new JLabel("Total Revenue: Loading...");
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        revenueLabel.setForeground(new Color(20, 160, 145));

        JButton addButton = new JButton("+ Record Sale");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showSaleForm());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(revenueLabel);
        right.add(addButton);

        panel.add(title, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);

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
        searchButton.addActionListener(e -> searchSales());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadSales());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setOpaque(false);

        toolbar.add(searchField);
        toolbar.add(searchButton);
        toolbar.add(refreshButton);

        String[] columns = {
            "Sale ID",
            "Product",
            "SKU",
            "Batch ID",
            "Recorded By",
            "Sale Date",
            "Quantity Sold",
            "Selling Price",
            "Total Amount"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(35);
        salesTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(salesTable);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // LOAD SALES
    private void loadSales() {

        try {
            displaySales(salesDAO.getAllSales());
            updateRevenue();

        } catch (SQLException e) {
            showError(e);
        }
    }

    // SEARCH SALES
    private void searchSales() {

        try {
            displaySales(
                salesDAO.searchSales(searchField.getText().trim())
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DISPLAY SALES
    private void displaySales(List<SalesTransaction> sales) {

        tableModel.setRowCount(0);

        for (SalesTransaction sale : sales) {

            BigDecimal total = sale.getSellingPrice()
                .multiply(BigDecimal.valueOf(sale.getQuantitySold()));

            tableModel.addRow(new Object[] {
                sale.getSaleId(),
                sale.getProductName(),
                sale.getSku(),
                sale.getBatchId(),
                sale.getRecordedBy(),
                sale.getSaleDate(),
                sale.getQuantitySold(),
                sale.getSellingPrice(),
                total
            });
        }
    }

    // UPDATE REVENUE
    private void updateRevenue() {

        try {

            BigDecimal revenue = salesDAO.getTotalRevenue();

            revenueLabel.setText(
                "Total Revenue: " + revenue.toPlainString()
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    // RECORD NEW SALE
    private void showSaleForm() {

        JTextField batchField = new JTextField();
        JTextField userField = new JTextField();
        JTextField quantityField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField dateField = new JTextField(
            LocalDate.now().toString()
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Inventory Batch ID:"));
        form.add(batchField);

        form.add(new JLabel("Recorded By (User ID):"));
        form.add(userField);

        form.add(new JLabel("Quantity Sold:"));
        form.add(quantityField);

        form.add(new JLabel("Selling Price Per Unit:"));
        form.add(priceField);

        form.add(new JLabel("Sale Date (YYYY-MM-DD):"));
        form.add(dateField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Record New Sale",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            int batchId = Integer.parseInt(
                batchField.getText().trim()
            );

            int recordedBy = Integer.parseInt(
                userField.getText().trim()
            );

            int quantity = Integer.parseInt(
                quantityField.getText().trim()
            );

            BigDecimal price = new BigDecimal(
                priceField.getText().trim()
            );

            Date saleDate = Date.valueOf(
                dateField.getText().trim()
            );

            if (batchId <= 0 || recordedBy <= 0 ||
                quantity <= 0 || price.signum() < 0) {

                throw new IllegalArgumentException(
                    "Please enter valid positive IDs and quantity. "
                    + "Price cannot be negative."
                );
            }

            SalesTransaction sale = new SalesTransaction(
                0,
                batchId,
                recordedBy,
                saleDate,
                quantity,
                price
            );

            if (salesDAO.recordSale(sale)) {

                JOptionPane.showMessageDialog(
                    this,
                    "Sale recorded and inventory updated successfully!"
                );

                loadSales();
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

    // ERROR MESSAGE
    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Sales Management Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
