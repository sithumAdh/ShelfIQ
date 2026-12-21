
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.PurchaseOrder;
import com.shelfiq.model.PurchaseOrderItem;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderDAO {

    // 1. GET ALL PURCHASE ORDERS
    public List<PurchaseOrder> getAllOrders() throws SQLException {

        List<PurchaseOrder> orders = new ArrayList<>();

        String sql = """
            SELECT * FROM purchaseorder
            ORDER BY OrderDate DESC, PurchaseOrderID DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        }

        return orders;
    }

    // 2. GET PURCHASE ORDER BY ID
    public PurchaseOrder getOrderById(int orderId)
            throws SQLException {

        String sql = """
            SELECT * FROM purchaseorder
            WHERE PurchaseOrderID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }

        return null;
    }

    // 3. GET ITEMS BELONGING TO AN ORDER
    public List<PurchaseOrderItem> getOrderItems(int orderId)
            throws SQLException {

        List<PurchaseOrderItem> items = new ArrayList<>();

        String sql = """
            SELECT * FROM purchaseorderitem
            WHERE PurchaseOrderID = ?
            ORDER BY POItemID
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    items.add(new PurchaseOrderItem(
                        rs.getInt("POItemID"),
                        rs.getInt("PurchaseOrderID"),
                        rs.getInt("ProductID"),
                        rs.getInt("QuantityOrdered"),
                        rs.getBigDecimal("UnitPrice")
                    ));
                }
            }
        }

        return items;
    }

    // 4. CREATE PURCHASE ORDER WITH ITEMS
    public boolean addPurchaseOrder(
            PurchaseOrder order,
            List<PurchaseOrderItem> items) throws SQLException {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                "A purchase order must contain at least one item."
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseOrderItem item : items) {

            if (item.getQuantityOrdered() <= 0 ||
                item.getUnitPrice() == null ||
                item.getUnitPrice().signum() < 0) {

                throw new IllegalArgumentException(
                    "Invalid product quantity or unit price."
                );
            }

            total = total.add(
                item.getUnitPrice().multiply(
                    BigDecimal.valueOf(item.getQuantityOrdered())
                )
            );
        }

        String orderSql = """
            INSERT INTO purchaseorder
            (ApprovedBy, SupplierID, OrderDate,
             ExpectedDeliveryDate, Status, TotalAmount)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String itemSql = """
            INSERT INTO purchaseorderitem
            (PurchaseOrderID, ProductID, QuantityOrdered, UnitPrice)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int orderId;

                try (PreparedStatement ps = con.prepareStatement(
                        orderSql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, order.getApprovedBy());
                    ps.setInt(2, order.getSupplierId());
                    ps.setDate(3, order.getOrderDate());
                    ps.setDate(4, order.getExpectedDeliveryDate());
                    ps.setString(5, order.getStatus());
                    ps.setBigDecimal(6, total);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "Could not generate purchase order ID."
                            );
                        }

                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(itemSql)) {

                    for (PurchaseOrderItem item : items) {

                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getProductId());
                        ps.setInt(3, item.getQuantityOrdered());
                        ps.setBigDecimal(4, item.getUnitPrice());

                        ps.addBatch();
                    }

                    ps.executeBatch();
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

    // 5. UPDATE PURCHASE ORDER STATUS
    public boolean updateOrderStatus(
            int orderId, String status) throws SQLException {

        String sql = """
            UPDATE purchaseorder
            SET Status = ?
            WHERE PurchaseOrderID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);

            return ps.executeUpdate() > 0;
        }
    }

    // 6. SEARCH PURCHASE ORDERS
    public List<PurchaseOrder> searchOrders(String keyword)
            throws SQLException {

        List<PurchaseOrder> orders = new ArrayList<>();

        String sql = """
            SELECT * FROM purchaseorder
            WHERE CAST(PurchaseOrderID AS CHAR) LIKE ?
               OR Status LIKE ?
            ORDER BY OrderDate DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }

        return orders;
    }

    // 7. MAP DATABASE RECORD
    private PurchaseOrder mapOrder(ResultSet rs)
            throws SQLException {

        return new PurchaseOrder(
            rs.getInt("PurchaseOrderID"),
            rs.getInt("ApprovedBy"),
            rs.getInt("SupplierID"),
            rs.getDate("OrderDate"),
            rs.getDate("ExpectedDeliveryDate"),
            rs.getString("Status"),
            rs.getBigDecimal("TotalAmount")
        );
    }
}
