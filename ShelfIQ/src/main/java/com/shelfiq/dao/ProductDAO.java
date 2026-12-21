
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // 1. GET ALL PRODUCTS
    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM product";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }

    // 2. GET PRODUCT BY ID
    public Product getProductById(int productId) throws SQLException {

        String sql = "SELECT * FROM product WHERE ProductID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapProduct(rs);
                }
            }
        }

        return null;
    }

    // 3. SEARCH PRODUCTS BY NAME OR SKU
    public List<Product> searchProducts(String keyword)
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM product "
                   + "WHERE ProductName LIKE ? OR SKU LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        }

        return products;
    }

    // 4. ADD PRODUCT
    public boolean addProduct(Product product) throws SQLException {

        String sql = "INSERT INTO product "
                + "(SKU, ProductName, OriginalPrice, "
                + "AverageDailySales, StandardDeviationSales, "
                + "ServiceLevelFactor, LeadTimeDays, "
                + "SafetyStock, ReorderPoint, CategoryID) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getProductName());
            ps.setBigDecimal(3, product.getOriginalPrice());
            ps.setBigDecimal(4, product.getAverageDailySales());
            ps.setBigDecimal(5, product.getStandardDeviationSales());
            ps.setBigDecimal(6, product.getServiceLevelFactor());
            ps.setObject(7, product.getLeadTimeDays());
            ps.setBigDecimal(8, product.getSafetyStock());
            ps.setBigDecimal(9, product.getReorderPoint());
            ps.setInt(10, product.getCategoryId());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. UPDATE PRODUCT
    public boolean updateProduct(Product product) throws SQLException {

        String sql = "UPDATE product SET "
                + "SKU = ?, ProductName = ?, OriginalPrice = ?, "
                + "AverageDailySales = ?, StandardDeviationSales = ?, "
                + "ServiceLevelFactor = ?, LeadTimeDays = ?, "
                + "SafetyStock = ?, ReorderPoint = ?, CategoryID = ? "
                + "WHERE ProductID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getProductName());
            ps.setBigDecimal(3, product.getOriginalPrice());
            ps.setBigDecimal(4, product.getAverageDailySales());
            ps.setBigDecimal(5, product.getStandardDeviationSales());
            ps.setBigDecimal(6, product.getServiceLevelFactor());
            ps.setObject(7, product.getLeadTimeDays());
            ps.setBigDecimal(8, product.getSafetyStock());
            ps.setBigDecimal(9, product.getReorderPoint());
            ps.setInt(10, product.getCategoryId());
            ps.setInt(11, product.getProductId());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. DELETE PRODUCT
    public boolean deleteProduct(int productId) throws SQLException {

        String sql = "DELETE FROM product WHERE ProductID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;
        }
    }

    // 7. MAP DATABASE RECORD TO PRODUCT OBJECT
    private Product mapProduct(ResultSet rs) throws SQLException {

        int leadTimeValue = rs.getInt("LeadTimeDays");

        Integer leadTime = rs.wasNull() ? null : leadTimeValue;

        return new Product(
                rs.getInt("ProductID"),
                rs.getString("SKU"),
                rs.getString("ProductName"),
                rs.getBigDecimal("OriginalPrice"),
                rs.getBigDecimal("AverageDailySales"),
                rs.getBigDecimal("StandardDeviationSales"),
                rs.getBigDecimal("ServiceLevelFactor"),
                leadTime,
                rs.getBigDecimal("SafetyStock"),
                rs.getBigDecimal("ReorderPoint"),
                rs.getInt("CategoryID")
        );
    }
}
