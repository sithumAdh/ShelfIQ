
package com.shelfiq.dao;

import com.shelfiq.database.DBConnection;
import com.shelfiq.model.DiscountedBatch;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AutomaticDiscountDAO {

    // GET ALL BATCHES WITH APPLICABLE DISCOUNTS
    public List<DiscountedBatch> getDiscountedBatches()
            throws SQLException {

        List<DiscountedBatch> batches = new ArrayList<>();

        String sql = """
            SELECT
                ib.BatchID,
                p.ProductName,
                p.SKU,
                c.CategoryName,
                ib.CurrentQuantity,
                ib.ExpiryDate,
                DATEDIFF(ib.ExpiryDate, CURRENT_DATE()) AS DaysToExpiry,
                p.OriginalPrice,

                (
                    SELECT dr.DiscountPercentage
                    FROM discountrule dr
                    WHERE dr.CategoryID = p.CategoryID
                    AND dr.DaysBeforeExpiry >=
                        DATEDIFF(ib.ExpiryDate, CURRENT_DATE())
                    ORDER BY
                        dr.DaysBeforeExpiry ASC,
                        dr.DiscountPercentage DESC,
                        dr.RuleID DESC
                    LIMIT 1
                ) AS DiscountPercentage

            FROM inventorybatch ib

            JOIN product p
                ON ib.ProductID = p.ProductID

            JOIN category c
                ON p.CategoryID = c.CategoryID

            WHERE ib.CurrentQuantity > 0
            AND ib.ExpiryDate >= CURRENT_DATE()

            HAVING DiscountPercentage IS NOT NULL

            ORDER BY ib.ExpiryDate ASC
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BigDecimal originalPrice =
                    rs.getBigDecimal("OriginalPrice");

                BigDecimal discount =
                    rs.getBigDecimal("DiscountPercentage");

                BigDecimal discountedPrice =
                    calculateDiscountedPrice(
                        originalPrice, discount
                    );

                DiscountedBatch batch = new DiscountedBatch(
                    rs.getInt("BatchID"),
                    rs.getString("ProductName"),
                    rs.getString("SKU"),
                    rs.getString("CategoryName"),
                    rs.getInt("CurrentQuantity"),
                    rs.getDate("ExpiryDate"),
                    rs.getLong("DaysToExpiry"),
                    originalPrice,
                    discount,
                    discountedPrice
                );

                batches.add(batch);
            }
        }

        return batches;
    }

    // CALCULATE DISCOUNTED PRICE
    public BigDecimal calculateDiscountedPrice(
            BigDecimal originalPrice,
            BigDecimal discountPercentage) {

        if (originalPrice == null ||
            discountPercentage == null ||
            originalPrice.signum() < 0 ||
            discountPercentage.signum() < 0 ||
            discountPercentage.compareTo(
                new BigDecimal("100")
            ) > 0) {

            throw new IllegalArgumentException(
                "Invalid price or discount percentage."
            );
        }

        BigDecimal discountAmount =
            originalPrice.multiply(discountPercentage)
                .divide(new BigDecimal("100"), 4,
                    RoundingMode.HALF_UP);

        return originalPrice.subtract(discountAmount)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
