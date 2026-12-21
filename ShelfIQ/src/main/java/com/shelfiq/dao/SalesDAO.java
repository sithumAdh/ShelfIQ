
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.SalesTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    // 1. GET ALL SALES
    public List<SalesTransaction> getAllSales()
            throws SQLException {

        List<SalesTransaction> sales = new ArrayList<>();

        String sql = """
            SELECT s.*, p.ProductName, p.SKU
            FROM salestransaction s
            JOIN inventorybatch ib ON s.BatchID = ib.BatchID
            JOIN product p ON ib.ProductID = p.ProductID
            ORDER BY s.SaleDate DESC, s.SaleID DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                sales.add(mapSale(rs));
            }
        }

        return sales;
    }

    // 2. GET SALE BY ID
    public SalesTransaction getSaleById(int saleId)
            throws SQLException {

        String sql = """
            SELECT s.*, p.ProductName, p.SKU
            FROM salestransaction s
            JOIN inventorybatch ib ON s.BatchID = ib.BatchID
            JOIN product p ON ib.ProductID = p.ProductID
            WHERE s.SaleID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, saleId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapSale(rs);
                }
            }
        }

        return null;
    }

    // 3. SEARCH SALES
    public List<SalesTransaction> searchSales(String keyword)
            throws SQLException {

        List<SalesTransaction> sales = new ArrayList<>();

        String sql = """
            SELECT s.*, p.ProductName, p.SKU
            FROM salestransaction s
            JOIN inventorybatch ib ON s.BatchID = ib.BatchID
            JOIN product p ON ib.ProductID = p.ProductID
            WHERE p.ProductName LIKE ?
               OR p.SKU LIKE ?
               OR CAST(s.SaleID AS CHAR) LIKE ?
            ORDER BY s.SaleDate DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sales.add(mapSale(rs));
                }
            }
        }

        return sales;
    }

    // 4. RECORD A SALE AND DEDUCT INVENTORY
    public boolean recordSale(SalesTransaction sale)
            throws SQLException {

        if (sale.getQuantitySold() <= 0 ||
            sale.getSellingPrice() == null ||
            sale.getSellingPrice().signum() < 0) {

            throw new IllegalArgumentException(
                "Invalid sale quantity or selling price."
            );
        }

        String stockSql = """
            SELECT CurrentQuantity
            FROM inventorybatch
            WHERE BatchID = ?
            FOR UPDATE
            """;

        String insertSql = """
            INSERT INTO salestransaction
            (BatchID, RecordedBy, SaleDate, QuantitySold, SellingPrice)
            VALUES (?, ?, ?, ?, ?)
            """;

        String updateSql = """
            UPDATE inventorybatch
            SET CurrentQuantity = CurrentQuantity - ?
            WHERE BatchID = ? AND CurrentQuantity >= ?
            """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int currentQuantity;

                try (PreparedStatement ps =
                        con.prepareStatement(stockSql)) {

                    ps.setInt(1, sale.getBatchId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Inventory batch not found."
                            );
                        }

                        currentQuantity = rs.getInt("CurrentQuantity");
                    }
                }

                if (sale.getQuantitySold() > currentQuantity) {
                    throw new SQLException(
                        "Insufficient stock. Available quantity: "
                        + currentQuantity
                    );
                }

                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setInt(1, sale.getBatchId());
                    ps.setInt(2, sale.getRecordedBy());
                    ps.setDate(3, sale.getSaleDate());
                    ps.setInt(4, sale.getQuantitySold());
                    ps.setBigDecimal(5, sale.getSellingPrice());

                    ps.executeUpdate();
                }

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, sale.getQuantitySold());
                    ps.setInt(2, sale.getBatchId());
                    ps.setInt(3, sale.getQuantitySold());

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Unable to update inventory quantity."
                        );
                    }
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;

            } finally {

                con.setAutoCommit(true);
            }
        }
    }

    // 5. CALCULATE TOTAL SALES REVENUE
    public java.math.BigDecimal getTotalRevenue()
            throws SQLException {

        String sql = """
            SELECT COALESCE(
                SUM(QuantitySold * SellingPrice), 0
            ) AS TotalRevenue
            FROM salestransaction
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal("TotalRevenue");
            }
        }

        return java.math.BigDecimal.ZERO;
    }

    // 6. MAP DATABASE RECORD
    private SalesTransaction mapSale(ResultSet rs)
            throws SQLException {

        SalesTransaction sale = new SalesTransaction(
            rs.getInt("SaleID"),
            rs.getInt("BatchID"),
            rs.getInt("RecordedBy"),
            rs.getDate("SaleDate"),
            rs.getInt("QuantitySold"),
            rs.getBigDecimal("SellingPrice")
        );

        sale.setProductName(rs.getString("ProductName"));
        sale.setSku(rs.getString("SKU"));

        return sale;
    }
}
