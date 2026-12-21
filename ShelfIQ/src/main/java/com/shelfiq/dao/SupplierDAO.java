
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
