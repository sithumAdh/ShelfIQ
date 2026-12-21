
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.ExpiryRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpiryDAO {

    // GET ALL BATCHES WITH EXPIRY INFORMATION
    public List<ExpiryRecord> getAllExpiryRecords()
            throws SQLException {

        List<ExpiryRecord> records = new ArrayList<>();

        String sql = """
            SELECT ib.BatchID, ib.ProductID, p.ProductName,
                   p.SKU, ib.CurrentQuantity, ib.ExpiryDate
            FROM inventorybatch ib
            JOIN product p ON ib.ProductID = p.ProductID
            WHERE ib.CurrentQuantity > 0
            ORDER BY ib.ExpiryDate ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                records.add(mapRecord(rs));
            }
        }

        return records;
    }

    // GET EXPIRED BATCHES
    public List<ExpiryRecord> getExpiredBatches()
            throws SQLException {

        return getRecordsByCondition("ib.ExpiryDate < CURRENT_DATE()");
    }

    // GET BATCHES EXPIRING WITHIN 7 DAYS
    public List<ExpiryRecord> getExpiringSoon()
            throws SQLException {

        return getRecordsByCondition(
            "ib.ExpiryDate BETWEEN CURRENT_DATE() "
            + "AND DATE_ADD(CURRENT_DATE(), INTERVAL 7 DAY)"
        );
    }

    // GET BATCHES EXPIRING WITHIN A SELECTED NUMBER OF DAYS
    public List<ExpiryRecord> getExpiringWithinDays(int days)
            throws SQLException {

        if (days < 0) {
            throw new IllegalArgumentException(
                "Days cannot be negative."
            );
        }

        List<ExpiryRecord> records = new ArrayList<>();

        String sql = """
            SELECT ib.BatchID, ib.ProductID, p.ProductName,
                   p.SKU, ib.CurrentQuantity, ib.ExpiryDate
            FROM inventorybatch ib
            JOIN product p ON ib.ProductID = p.ProductID
            WHERE ib.CurrentQuantity > 0
            AND ib.ExpiryDate BETWEEN CURRENT_DATE()
            AND DATE_ADD(CURRENT_DATE(), INTERVAL ? DAY)
            ORDER BY ib.ExpiryDate ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, days);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRecord(rs));
                }
            }
        }

        return records;
    }

    // REUSABLE QUERY FOR EXPIRY CONDITIONS
    private List<ExpiryRecord> getRecordsByCondition(String condition)
            throws SQLException {

        List<ExpiryRecord> records = new ArrayList<>();

        String sql = """
            SELECT ib.BatchID, ib.ProductID, p.ProductName,
                   p.SKU, ib.CurrentQuantity, ib.ExpiryDate
            FROM inventorybatch ib
            JOIN product p ON ib.ProductID = p.ProductID
            WHERE ib.CurrentQuantity > 0
            AND
            """ + condition + " ORDER BY ib.ExpiryDate ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                records.add(mapRecord(rs));
            }
        }

        return records;
    }

    // MAP DATABASE RECORD
    private ExpiryRecord mapRecord(ResultSet rs)
            throws SQLException {

        return new ExpiryRecord(
            rs.getInt("BatchID"),
            rs.getInt("ProductID"),
            rs.getString("ProductName"),
            rs.getString("SKU"),
            rs.getInt("CurrentQuantity"),
            rs.getDate("ExpiryDate")
        );
    }
}
