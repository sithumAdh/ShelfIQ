
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.util.PasswordUtil;
import com.shelfiq.model.User;

import java.sql.*;

public class UserDAO {

    // AUTHENTICATE USER

public User authenticate(String email, String password)
        throws SQLException {

    String sql = """
        SELECT UserID, FullName, Email, Password,
               PhoneNumber, Role
        FROM user
        WHERE Email = ?
        """;

    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, email);

        try (ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                return null;
            }

            String storedPassword = rs.getString("Password");

            boolean isBCrypt =
                storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$");

            boolean valid;

            if (isBCrypt) {
                valid = PasswordUtil.checkPassword(
                    password, storedPassword
                );
            } else {
                valid = password.equals(storedPassword);

                if (valid) {
                    String newHash =
                        PasswordUtil.hashPassword(password);

                    try (PreparedStatement update =
                        con.prepareStatement(
                            "UPDATE user SET Password = ? WHERE UserID = ?")) {

                        update.setString(1, newHash);
                        update.setInt(2, rs.getInt("UserID"));
                        update.executeUpdate();
                    }
                }
            }

            if (!valid) {
                return null;
            }

            return new User(
                rs.getInt("UserID"),
                rs.getString("FullName"),
                rs.getString("Email"),
                rs.getString("PhoneNumber"),
                rs.getString("Role")
            );
        }
    }
}

    // REGISTER USER
    public boolean registerUser(
            String fullName,
            String email,
            String password,
            String phoneNumber,
            String role) throws SQLException {

        String hashedPassword =
                PasswordUtil.hashPassword(password);

        String sql = """
            INSERT INTO user
            (FullName, Email, Password, PhoneNumber, Role)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, hashedPassword);
            ps.setString(4, phoneNumber);
            ps.setString(5, role);

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE PASSWORD
    public boolean updatePassword(
            int userId, String newPassword)
            throws SQLException {

        String hashedPassword =
                PasswordUtil.hashPassword(newPassword);

        String sql = """
            UPDATE user
            SET Password = ?
            WHERE UserID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }
}
