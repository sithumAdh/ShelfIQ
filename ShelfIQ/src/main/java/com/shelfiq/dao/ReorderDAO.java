
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.ReorderRecord;

import java.math.BigDecimal;
import java.math.MathContext;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReorderDAO {

    private static final MathContext MC = MathContext.DECIMAL128;

    // GET ALL PRODUCTS WITH CURRENT STOCK
    public List<ReorderRecord> getAllReorderRecords()
            throws SQLException {

        List<ReorderRecord> records = new ArrayList<>();

        String sql = """
            SELECT p.*,
                   COALESCE(s.CurrentStock, 0) AS CurrentStock
            FROM product p
            LEFT JOIN (
                SELECT ProductID, SUM(CurrentQuantity) AS CurrentStock
                FROM inventorybatch
                WHERE CurrentQuantity > 0
                GROUP BY ProductID
            ) s ON p.ProductID = s.ProductID
            ORDER BY p.ProductName
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BigDecimal ads = rs.getBigDecimal("AverageDailySales");
                BigDecimal deviation =
                        rs.getBigDecimal("StandardDeviationSales");
                BigDecimal z =
                        rs.getBigDecimal("ServiceLevelFactor");

                int leadTimeValue = rs.getInt("LeadTimeDays");
                Integer leadTime = rs.wasNull() ? null : leadTimeValue;

                if (ads == null || deviation == null ||
                    z == null || leadTime == null) {

                    continue;
                }

                BigDecimal safetyStock = calculateSafetyStock(
                        z, leadTime, deviation
                );

                BigDecimal reorderPoint = calculateReorderPoint(
                        ads, leadTime, safetyStock
                );

                ReorderRecord record = new ReorderRecord(
                        rs.getInt("ProductID"),
                        rs.getString("SKU"),
                        rs.getString("ProductName"),
                        ads,
                        deviation,
                        z,
                        leadTime,
                        safetyStock,
                        reorderPoint,
                        rs.getInt("CurrentStock")
                );

                records.add(record);
            }
        }

        return records;
    }

    // CALCULATE SAFETY STOCK
    public BigDecimal calculateSafetyStock(
            BigDecimal z,
            int leadTime,
            BigDecimal standardDeviation) {

        if (leadTime < 0) {
            throw new IllegalArgumentException(
                    "Lead time cannot be negative."
            );
        }

        BigDecimal leadTimeRoot =
                BigDecimal.valueOf(leadTime).sqrt(MC);

        return z.multiply(leadTimeRoot, MC)
                .multiply(standardDeviation, MC)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // CALCULATE REORDER POINT
    public BigDecimal calculateReorderPoint(
            BigDecimal ads,
            int leadTime,
            BigDecimal safetyStock) {

        return ads.multiply(BigDecimal.valueOf(leadTime), MC)
                .add(safetyStock, MC)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // SAVE CALCULATED VALUES TO PRODUCT TABLE
    public boolean updateReorderCalculations(
            int productId,
            BigDecimal safetyStock,
            BigDecimal reorderPoint) throws SQLException {

        String sql = """
            UPDATE product
            SET SafetyStock = ?, ReorderPoint = ?
            WHERE ProductID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, safetyStock);
            ps.setBigDecimal(2, reorderPoint);
            ps.setInt(3, productId);

            return ps.executeUpdate() > 0;
        }
    }

    // SAVE ALL REORDER CALCULATIONS
    public void updateAllReorderCalculations()
            throws SQLException {

        List<ReorderRecord> records = getAllReorderRecords();

        String sql = """
            UPDATE product
            SET SafetyStock = ?, ReorderPoint = ?
            WHERE ProductID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (ReorderRecord record : records) {

                ps.setBigDecimal(1, record.getSafetyStock());
                ps.setBigDecimal(2, record.getReorderPoint());
                ps.setInt(3, record.getProductId());

                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // GET PRODUCTS THAT REQUIRE REORDERING
    public List<ReorderRecord> getProductsRequiringReorder()
            throws SQLException {

        List<ReorderRecord> allRecords = getAllReorderRecords();

        List<ReorderRecord> reorderList = new ArrayList<>();

        for (ReorderRecord record : allRecords) {

            if (record.isReorderRequired()) {
                reorderList.add(record);
            }
        }

        return reorderList;
    }
}
