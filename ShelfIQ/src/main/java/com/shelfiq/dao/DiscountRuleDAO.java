
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.DiscountRule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiscountRuleDAO {

    // GET ALL DISCOUNT RULES
    public List<DiscountRule> getAllRules() throws SQLException {

        List<DiscountRule> rules = new ArrayList<>();

        String sql = """
            SELECT * FROM discountrule
            ORDER BY CategoryID, DaysBeforeExpiry
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rules.add(mapRule(rs));
            }
        }

        return rules;
    }

    // GET RULE BY ID
    public DiscountRule getRuleById(int ruleId)
            throws SQLException {

        String sql = """
            SELECT * FROM discountrule
            WHERE RuleID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ruleId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapRule(rs);
                }
            }
        }

        return null;
    }

    // ADD DISCOUNT RULE
    public boolean addRule(DiscountRule rule)
            throws SQLException {

        validateRule(rule);

        String sql = """
            INSERT INTO discountrule
            (CategoryID, DaysBeforeExpiry, DiscountPercentage)
            VALUES (?, ?, ?)
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rule.getCategoryId());
            ps.setInt(2, rule.getDaysBeforeExpiry());
            ps.setBigDecimal(3, rule.getDiscountPercentage());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE DISCOUNT RULE
    public boolean updateRule(DiscountRule rule)
            throws SQLException {

        validateRule(rule);

        String sql = """
            UPDATE discountrule
            SET CategoryID = ?,
                DaysBeforeExpiry = ?,
                DiscountPercentage = ?
            WHERE RuleID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, rule.getCategoryId());
            ps.setInt(2, rule.getDaysBeforeExpiry());
            ps.setBigDecimal(3, rule.getDiscountPercentage());
            ps.setInt(4, rule.getRuleId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE DISCOUNT RULE
    public boolean deleteRule(int ruleId)
            throws SQLException {

        String sql = """
            DELETE FROM discountrule
            WHERE RuleID = ?
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ruleId);

            return ps.executeUpdate() > 0;
        }
    }

    // SEARCH DISCOUNT RULES
    public List<DiscountRule> searchRules(String keyword)
            throws SQLException {

        List<DiscountRule> rules = new ArrayList<>();

        String sql = """
            SELECT * FROM discountrule
            WHERE CAST(RuleID AS CHAR) LIKE ?
               OR CAST(CategoryID AS CHAR) LIKE ?
               OR CAST(DaysBeforeExpiry AS CHAR) LIKE ?
               OR CAST(DiscountPercentage AS CHAR) LIKE ?
            ORDER BY CategoryID
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            for (int i = 1; i <= 4; i++) {
                ps.setString(i, search);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    rules.add(mapRule(rs));
                }
            }
        }

        return rules;
    }

    // VALIDATE RULE
    private void validateRule(DiscountRule rule) {

        if (rule == null ||
            rule.getCategoryId() <= 0 ||
            rule.getDaysBeforeExpiry() < 0 ||
            rule.getDiscountPercentage() == null ||
            rule.getDiscountPercentage().signum() <= 0 ||
            rule.getDiscountPercentage().compareTo(
                new java.math.BigDecimal("100")
            ) > 0) {

            throw new IllegalArgumentException(
                "Invalid discount rule details."
            );
        }
    }

    // MAP DATABASE RECORD
    private DiscountRule mapRule(ResultSet rs)
            throws SQLException {

        return new DiscountRule(
            rs.getInt("RuleID"),
            rs.getInt("CategoryID"),
            rs.getInt("DaysBeforeExpiry"),
            rs.getBigDecimal("DiscountPercentage")
        );
    }
}
