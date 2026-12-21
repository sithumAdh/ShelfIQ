
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoodsReceivingDAO {

    // RECEIVE A PURCHASE ORDER AND CREATE INVENTORY BATCHES
    public boolean receiveOrder(
            int orderId,
            int recordedBy,
            Date receivedDate,
            Date expiryDate) throws SQLException {

        if (orderId <= 0 || recordedBy <= 0 ||
            receivedDate == null || expiryDate == null ||
            expiryDate.before(receivedDate)) {

            throw new IllegalArgumentException(
                "Please provide valid receiving details."
            );
        }

        String orderSql = """
            SELECT Status
            FROM purchaseorder
            WHERE PurchaseOrderID = ?
            FOR UPDATE
            """;

        String itemsSql = """
            SELECT ProductID, QuantityOrdered
            FROM purchaseorderitem
            WHERE PurchaseOrderID = ?
            """;

        String insertBatchSql = """
            INSERT INTO inventorybatch
            (ProductID, RecordedBy, QuantityReceived,
             CurrentQuantity, ReceivedDate, ExpiryDate, BatchStatus)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        String updateOrderSql = """
            UPDATE purchaseorder
            SET Status = 'Received'
            WHERE PurchaseOrderID = ?
            """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // CHECK PURCHASE ORDER
                try (PreparedStatement ps =
                        con.prepareStatement(orderSql)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Purchase order not found."
                            );
                        }

                        String status = rs.getString("Status");

                        if ("Received".equalsIgnoreCase(status) ||
                            "Cancelled".equalsIgnoreCase(status)) {

                            throw new SQLException(
                                "This order cannot be received. "
                                + "Current status: " + status
                            );
                        }
                    }
                }

                // RETRIEVE ORDER ITEMS
                List<int[]> items = new ArrayList<>();

                try (PreparedStatement ps =
                        con.prepareStatement(itemsSql)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            items.add(new int[] {
                                rs.getInt("ProductID"),
                                rs.getInt("QuantityOrdered")
                            });
                        }
                    }
                }

                if (items.isEmpty()) {
                    throw new SQLException(
                        "This purchase order has no items."
                    );
                }

                // CREATE INVENTORY BATCHES
                try (PreparedStatement ps =
                        con.prepareStatement(insertBatchSql)) {

                    for (int[] item : items) {

                        ps.setInt(1, item[0]);
                        ps.setInt(2, recordedBy);
                        ps.setInt(3, item[1]);
                        ps.setInt(4, item[1]);
                        ps.setDate(5, receivedDate);
                        ps.setDate(6, expiryDate);
                        ps.setString(7, "Available");

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // UPDATE PURCHASE ORDER STATUS
                try (PreparedStatement ps =
                        con.prepareStatement(updateOrderSql)) {

                    ps.setInt(1, orderId);
                    ps.executeUpdate();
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
}
