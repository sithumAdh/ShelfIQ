
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoodsReceivingDAO {

    private void checkReceivingPermission(User user)
            throws SQLException {

        if (user == null ||
            !(user.getRole().equalsIgnoreCase("Store Manager")
            || user.getRole().equalsIgnoreCase("Inventory Staff"))) {

            throw new SQLInvalidAuthorizationSpecException(
                "Access denied. Goods Receiving permission required."
            );
        }
    }

    // GET RECEIVABLE PURCHASE ORDERS
    public List<Object[]> getReceivableOrders(User user)
            throws SQLException {

        checkReceivingPermission(user);

        List<Object[]> orders = new ArrayList<>();

        String sql = """
            SELECT PurchaseOrderID, SupplierID, OrderDate,
                   ExpectedDeliveryDate, Status, TotalAmount
            FROM purchaseorder
            WHERE Status IN ('Approved', 'Ordered')
            ORDER BY OrderDate DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                orders.add(new Object[] {
                    rs.getInt("PurchaseOrderID"),
                    rs.getInt("SupplierID"),
                    rs.getDate("OrderDate"),
                    rs.getDate("ExpectedDeliveryDate"),
                    rs.getString("Status"),
                    rs.getBigDecimal("TotalAmount")
                });
            }
        }

        return orders;
    }

    // RECEIVE PURCHASE ORDER AND CREATE INVENTORY BATCHES
    public boolean receiveOrder(
            int orderId,
            Date receivedDate,
            Date expiryDate,
            User user) throws SQLException {

        checkReceivingPermission(user);

        if (orderId <= 0 ||
            receivedDate == null ||
            expiryDate == null ||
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
            AND Status IN ('Approved', 'Ordered')
            """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // VERIFY ORDER STATUS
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

                        if (!"Approved".equalsIgnoreCase(status)
                            && !"Ordered".equalsIgnoreCase(status)) {

                            throw new SQLException(
                                "Only Approved or Ordered purchase orders "
                                + "can be received. Current status: " + status
                            );
                        }
                    }
                }

                // GET ORDER ITEMS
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
                        ps.setInt(2, user.getUserId());
                        ps.setInt(3, item[1]);
                        ps.setInt(4, item[1]);
                        ps.setDate(5, receivedDate);
                        ps.setDate(6, expiryDate);
                        ps.setString(7, "Available");

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                // UPDATE PURCHASE ORDER
                try (PreparedStatement ps =
                        con.prepareStatement(updateOrderSql)) {

                    ps.setInt(1, orderId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Could not update purchase order status."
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
}
