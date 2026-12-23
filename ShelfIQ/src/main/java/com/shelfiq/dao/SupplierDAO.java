
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    // GET ALL SUPPLIERS
    public List<Supplier> getAllSuppliers() throws SQLException {

        List<Supplier> suppliers = new ArrayList<>();

        String sql = """
            SELECT UserID, FullName, Email, PhoneNumber
            FROM user
            WHERE Role = 'Supplier'
            ORDER BY FullName
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                suppliers.add(mapSupplier(rs));
            }
        }

        return suppliers;
    }

    // GET SUPPLIER BY ID
    public Supplier getSupplierById(int supplierId)
            throws SQLException {

        String sql = """
            SELECT UserID, FullName, Email, PhoneNumber
            FROM user
            WHERE UserID = ? AND Role = 'Supplier'
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapSupplier(rs);
                }
            }
        }

        return null;
    }

    // SEARCH SUPPLIERS
    public List<Supplier> searchSuppliers(String keyword)
            throws SQLException {

        List<Supplier> suppliers = new ArrayList<>();

        String sql = """
            SELECT UserID, FullName, Email, PhoneNumber
            FROM user
            WHERE Role = 'Supplier'
            AND (FullName LIKE ? OR Email LIKE ?
                 OR PhoneNumber LIKE ?)
            ORDER BY FullName
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    suppliers.add(mapSupplier(rs));
                }
            }
        }

        return suppliers;
    }

    // ADD SUPPLIER
    public boolean addSupplier(
            Supplier supplier, String password)
            throws SQLException {

        String sql = """
            INSERT INTO user
            (FullName, Email, Password, PhoneNumber, Role)
            VALUES (?, ?, ?, ?, 'Supplier')
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, supplier.getFullName());
            ps.setString(2, supplier.getEmail());
            ps.setString(3, password);
            ps.setString(4, supplier.getPhoneNumber());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE SUPPLIER
    public boolean updateSupplier(Supplier supplier)
            throws SQLException {

        String sql = """
            UPDATE user
            SET FullName = ?, Email = ?, PhoneNumber = ?
            WHERE UserID = ? AND Role = 'Supplier'
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, supplier.getFullName());
            ps.setString(2, supplier.getEmail());
            ps.setString(3, supplier.getPhoneNumber());
            ps.setInt(4, supplier.getSupplierId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE SUPPLIER
    public boolean deleteSupplier(int supplierId)
            throws SQLException {

        String sql = """
            DELETE FROM user
            WHERE UserID = ? AND Role = 'Supplier'
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            return ps.executeUpdate() > 0;
        }
    }

    
    // GET SUPPLIER PURCHASE ORDERS
    public List<Object[]> getSupplierOrders(int supplierId)
            throws SQLException {

        List<Object[]> orders = new ArrayList<>();

        String sql = """
            SELECT
                po.PurchaseOrderID,
                po.OrderDate,
                po.ExpectedDeliveryDate,
                po.Status,
                po.TotalAmount,
                COUNT(poi.POItemID) AS TotalItems
            FROM PurchaseOrder po
            LEFT JOIN PurchaseOrderItem poi
                ON po.PurchaseOrderID = poi.PurchaseOrderID
            WHERE po.SupplierID = ?
            GROUP BY
                po.PurchaseOrderID,
                po.OrderDate,
                po.ExpectedDeliveryDate,
                po.Status,
                po.TotalAmount
            ORDER BY po.OrderDate DESC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orders.add(new Object[] {
                        rs.getInt("PurchaseOrderID"),
                        rs.getDate("OrderDate"),
                        rs.getDate("ExpectedDeliveryDate"),
                        rs.getString("Status"),
                        rs.getBigDecimal("TotalAmount"),
                        rs.getInt("TotalItems")
                    });
                }
            }
        }

        return orders;
    }

    // GET PURCHASE ORDER ITEMS
    public List<Object[]> getOrderItems(
            int purchaseOrderId, int supplierId)
            throws SQLException {

        List<Object[]> items = new ArrayList<>();

        String sql = """
            SELECT
                p.ProductName,
                p.SKU,
                poi.QuantityOrdered,
                poi.UnitPrice,
                poi.QuantityOrdered * poi.UnitPrice AS Subtotal
            FROM PurchaseOrderItem poi
            JOIN Product p
                ON poi.ProductID = p.ProductID
            JOIN PurchaseOrder po
                ON poi.PurchaseOrderID = po.PurchaseOrderID
            WHERE po.PurchaseOrderID = ?
            AND po.SupplierID = ?
            ORDER BY p.ProductName
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, purchaseOrderId);
            ps.setInt(2, supplierId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    items.add(new Object[] {
                        rs.getString("ProductName"),
                        rs.getString("SKU"),
                        rs.getInt("QuantityOrdered"),
                        rs.getBigDecimal("UnitPrice"),
                        rs.getBigDecimal("Subtotal")
                    });
                }
            }
        }

        return items;
    }

    
    // MAP DATABASE RECORD
    private Supplier mapSupplier(ResultSet rs)
            throws SQLException {

        return new Supplier(
            rs.getInt("UserID"),
            rs.getString("FullName"),
            rs.getString("Email"),
            rs.getString("PhoneNumber")
        );
    }
}
