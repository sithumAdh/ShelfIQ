
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ReportsDAO {

    // TOTAL SALES REVENUE
    public BigDecimal getTotalRevenue() throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(QuantitySold * SellingPrice), 0)
            FROM SalesTransaction
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    // TOTAL UNITS SOLD
    public int getTotalUnitsSold() throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(QuantitySold), 0)
            FROM SalesTransaction
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    // LOW STOCK PRODUCTS
    public List<Object[]> getLowStockProducts()
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        String sql = """
            SELECT
                p.ProductID,
                p.ProductName,
                COALESCE(SUM(ib.CurrentQuantity), 0) AS TotalStock,
                p.ReorderPoint
            FROM Product p
            LEFT JOIN InventoryBatch ib
                ON p.ProductID = ib.ProductID
            GROUP BY
                p.ProductID,
                p.ProductName,
                p.ReorderPoint
            HAVING TotalStock <= p.ReorderPoint
            ORDER BY TotalStock ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new Object[] {
                    rs.getInt("ProductID"),
                    rs.getString("ProductName"),
                    rs.getInt("TotalStock"),
                    rs.getBigDecimal("ReorderPoint")
                });
            }
        }

        return results;
    }

    // EXPIRING INVENTORY
    public List<Object[]> getExpiringInventory()
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        String sql = """
            SELECT
                ib.BatchID,
                p.ProductName,
                ib.CurrentQuantity,
                ib.ExpiryDate,
                DATEDIFF(ib.ExpiryDate, CURRENT_DATE()) AS DaysRemaining
            FROM InventoryBatch ib
            JOIN Product p
                ON ib.ProductID = p.ProductID
            WHERE ib.CurrentQuantity > 0
            AND ib.ExpiryDate >= CURRENT_DATE()
            AND ib.ExpiryDate <= DATE_ADD(CURRENT_DATE(), INTERVAL 30 DAY)
            ORDER BY ib.ExpiryDate ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new Object[] {
                    rs.getInt("BatchID"),
                    rs.getString("ProductName"),
                    rs.getInt("CurrentQuantity"),
                    rs.getDate("ExpiryDate"),
                    rs.getInt("DaysRemaining")
                });
            }
        }

        return results;
    }

    // MONTHLY SALES REPORT
    public List<Object[]> getMonthlySales()
            throws SQLException {

        List<Object[]> results = new ArrayList<>();

        String sql = """
            SELECT
                DATE_FORMAT(SaleDate, '%Y-%m') AS SaleMonth,
                SUM(QuantitySold) AS UnitsSold,
                SUM(QuantitySold * SellingPrice) AS Revenue
            FROM SalesTransaction
            GROUP BY DATE_FORMAT(SaleDate, '%Y-%m')
            ORDER BY SaleMonth DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new Object[] {
                    rs.getString("SaleMonth"),
                    rs.getInt("UnitsSold"),
                    rs.getBigDecimal("Revenue")
                });
            }
        }

        return results;
    }
}
