
package com.shelfiq.ui;

import com.shelfiq.dao.ProductDAO;
import com.shelfiq.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductManagementPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public ProductManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);

        loadProducts();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel("Product Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JButton addButton = new JButton("+ Add Product");
        addButton.setBackground(new Color(20, 160, 145));
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> showProductForm(null));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setOpaque(false);
        right.add(addButton);

        panel.add(title, BorderLayout.WEST);
        panel.add(right, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 35));
        searchField.setToolTipText("Search by product name or SKU");

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchProducts());

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadProducts());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        toolbar.add(searchPanel, BorderLayout.WEST);

        String[] columns = {
            "ID", "SKU", "Product Name", "Price",
            "Daily Sales", "Safety Stock", "Reorder Point", "Category ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setRowHeight(35);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(productTable);

        JButton editButton = new JButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedProduct());

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedProduct());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(editButton);
        actions.add(deleteButton);

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    public void loadProducts() {

        try {
            displayProducts(productDAO.getAllProducts());

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void searchProducts() {

        try {
            displayProducts(
                productDAO.searchProducts(searchField.getText().trim())
            );

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void displayProducts(List<Product> products) {

        tableModel.setRowCount(0);

        for (Product product : products) {

            tableModel.addRow(new Object[] {
                product.getProductId(),
                product.getSku(),
                product.getProductName(),
                product.getOriginalPrice(),
                product.getAverageDailySales(),
                product.getSafetyStock(),
                product.getReorderPoint(),
                product.getCategoryId()
            });
        }
    }

    private void showProductForm(Product existingProduct) {

        JTextField skuField = new JTextField(
            existingProduct == null ? "" : existingProduct.getSku()
        );

        JTextField nameField = new JTextField(
            existingProduct == null ? "" : existingProduct.getProductName()
        );

        JTextField priceField = new JTextField(
            existingProduct == null ? "" :
                existingProduct.getOriginalPrice().toString()
        );

        JTextField dailySalesField = new JTextField(
            existingProduct == null ? "" :
                value(existingProduct.getAverageDailySales())
        );

        JTextField deviationField = new JTextField(
            existingProduct == null ? "" :
                value(existingProduct.getStandardDeviationSales())
        );

        JTextField serviceLevelField = new JTextField(
            existingProduct == null ? "" :
                value(existingProduct.getServiceLevelFactor())
        );

        JTextField leadTimeField = new JTextField(
            existingProduct == null ? "" :
                value(existingProduct.getLeadTimeDays())
        );

        JTextField categoryField = new JTextField(
            existingProduct == null ? "" :
                String.valueOf(existingProduct.getCategoryId())
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("SKU:"));
        form.add(skuField);

        form.add(new JLabel("Product Name:"));
        form.add(nameField);

        form.add(new JLabel("Original Price:"));
        form.add(priceField);

        form.add(new JLabel("Average Daily Sales:"));
        form.add(dailySalesField);

        form.add(new JLabel("Standard Deviation:"));
        form.add(deviationField);

        form.add(new JLabel("Service Level Factor:"));
        form.add(serviceLevelField);

        form.add(new JLabel("Lead Time (Days):"));
        form.add(leadTimeField);

        form.add(new JLabel("Category ID:"));
        form.add(categoryField);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            existingProduct == null ? "Add Product" : "Edit Product",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String sku = skuField.getText().trim();
            String name = nameField.getText().trim();

            if (sku.isEmpty() || name.isEmpty()) {
                throw new IllegalArgumentException(
                    "SKU and Product Name are required."
                );
            }

            BigDecimal price = new BigDecimal(priceField.getText().trim());

            BigDecimal ads = decimalOrNull(dailySalesField.getText());
            BigDecimal deviation = decimalOrNull(deviationField.getText());
            BigDecimal service = decimalOrNull(serviceLevelField.getText());

            Integer leadTime = leadTimeField.getText().trim().isEmpty()
                ? null
                : Integer.valueOf(leadTimeField.getText().trim());

            int categoryId = Integer.parseInt(
                categoryField.getText().trim()
            );

            if (price.signum() < 0 ||
                (ads != null && ads.signum() < 0) ||
                (deviation != null && deviation.signum() < 0) ||
                (service != null && service.signum() < 0) ||
                (leadTime != null && leadTime < 0)) {

                throw new IllegalArgumentException(
                    "Numeric values cannot be negative."
                );
            }

            BigDecimal safetyStock = existingProduct == null
                ? BigDecimal.ZERO
                : existingProduct.getSafetyStock();

            BigDecimal reorderPoint = existingProduct == null
                ? BigDecimal.ZERO
                : existingProduct.getReorderPoint();

            Product product = new Product(
                existingProduct == null ? 0 : existingProduct.getProductId(),
                sku,
                name,
                price,
                ads,
                deviation,
                service,
                leadTime,
                safetyStock,
                reorderPoint,
                categoryId
            );

            boolean success;

            if (existingProduct == null) {
                success = productDAO.addProduct(product);
            } else {
                success = productDAO.updateProduct(product);
            }

            if (success) {
                JOptionPane.showMessageDialog(this, "Product saved successfully!");
                loadProducts();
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

    private void editSelectedProduct() {

        int row = productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int productId = (int) tableModel.getValueAt(row, 0);

        try {
            Product product = productDAO.getProductById(productId);

            if (product != null) {
                showProductForm(product);
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void deleteSelectedProduct() {

        int row = productTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int productId = (int) tableModel.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this product?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (productDAO.deleteProduct(productId)) {
                JOptionPane.showMessageDialog(this, "Product deleted successfully!");
                loadProducts();
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }

    private BigDecimal decimalOrNull(String value) {

        return value.trim().isEmpty()
            ? null
            : new BigDecimal(value.trim());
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
