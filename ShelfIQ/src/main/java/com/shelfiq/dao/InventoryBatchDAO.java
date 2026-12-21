
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.InventoryBatch;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryBatchDAO {

    // 1. GET ALL INVENTORY BATCHES
    public List<InventoryBatch> getAllBatches() throws SQLException {

        List<InventoryBatch> batches = new ArrayList<>();

        String sql = "SELECT * FROM inventorybatch ORDER BY BatchID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                batches.add(mapBatch(rs));
            }
        }

        return batches;
    }

    // 2. GET BATCH BY ID
    public InventoryBatch getBatchById(int batchId) throws SQLException {

        String sql = "SELECT * FROM inventorybatch WHERE BatchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBatch(rs);
                }
            }
        }

        return null;
    }

    // 3. SEARCH BATCHES BY PRODUCT NAME OR STATUS
    public List<InventoryBatch> searchBatches(String keyword)
            throws SQLException {

        List<InventoryBatch> batches = new ArrayList<>();

        String sql = "SELECT ib.* FROM inventorybatch ib "
                + "JOIN product p ON ib.ProductID = p.ProductID "
                + "WHERE p.ProductName LIKE ? "
                + "OR ib.BatchStatus LIKE ? "
                + "OR CAST(ib.BatchID AS CHAR) LIKE ? "
                + "ORDER BY ib.BatchID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    batches.add(mapBatch(rs));
                }
            }
        }

        return batches;
    }

    // 4. ADD NEW BATCH
    public boolean addBatch(InventoryBatch batch) throws SQLException {

        String sql = "INSERT INTO inventorybatch "
                + "(ProductID, RecordedBy, QuantityReceived, "
                + "CurrentQuantity, ReceivedDate, ExpiryDate, BatchStatus) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batch.getProductId());
            ps.setInt(2, batch.getRecordedBy());
            ps.setInt(3, batch.getQuantityReceived());
            ps.setInt(4, batch.getCurrentQuantity());
            ps.setDate(5, batch.getReceivedDate());
            ps.setDate(6, batch.getExpiryDate());
            ps.setString(7, batch.getBatchStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. UPDATE BATCH
    public boolean updateBatch(InventoryBatch batch) throws SQLException {

        String sql = "UPDATE inventorybatch SET "
                + "ProductID = ?, RecordedBy = ?, "
                + "QuantityReceived = ?, CurrentQuantity = ?, "
                + "ReceivedDate = ?, ExpiryDate = ?, BatchStatus = ? "
                + "WHERE BatchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batch.getProductId());
            ps.setInt(2, batch.getRecordedBy());
            ps.setInt(3, batch.getQuantityReceived());
            ps.setInt(4, batch.getCurrentQuantity());
            ps.setDate(5, batch.getReceivedDate());
            ps.setDate(6, batch.getExpiryDate());
            ps.setString(7, batch.getBatchStatus());
            ps.setInt(8, batch.getBatchId());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. DELETE BATCH
    public boolean deleteBatch(int batchId) throws SQLException {

        String sql = "DELETE FROM inventorybatch WHERE BatchID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batchId);

            return ps.executeUpdate() > 0;
        }
    }

    // 7. MAP DATABASE RECORD TO INVENTORYBATCH OBJECT
    private InventoryBatch mapBatch(ResultSet rs) throws SQLException {

        return new InventoryBatch(
                rs.getInt("BatchID"),
                rs.getInt("ProductID"),
                rs.getInt("RecordedBy"),
                rs.getInt("QuantityReceived"),
                rs.getInt("CurrentQuantity"),
                rs.getDate("ReceivedDate"),
                rs.getDate("ExpiryDate"),
                rs.getString("BatchStatus")
        );
    }
}
