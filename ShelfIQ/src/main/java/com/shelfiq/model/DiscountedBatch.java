
package com.shelfiq.model;

import java.math.BigDecimal;
import java.sql.Date;

public class DiscountedBatch {

    private int batchId;
    private String productName;
    private String sku;
    private String categoryName;
    private int currentQuantity;
    private Date expiryDate;
    private long daysToExpiry;
    private BigDecimal originalPrice;
    private BigDecimal discountPercentage;
    private BigDecimal discountedPrice;

    public DiscountedBatch(
            int batchId,
            String productName,
            String sku,
            String categoryName,
            int currentQuantity,
            Date expiryDate,
            long daysToExpiry,
            BigDecimal originalPrice,
            BigDecimal discountPercentage,
            BigDecimal discountedPrice) {

        this.batchId = batchId;
        this.productName = productName;
        this.sku = sku;
        this.categoryName = categoryName;
        this.currentQuantity = currentQuantity;
        this.expiryDate = expiryDate;
        this.daysToExpiry = daysToExpiry;
        this.originalPrice = originalPrice;
        this.discountPercentage = discountPercentage;
        this.discountedPrice = discountedPrice;
    }

    public int getBatchId() {
        return batchId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public long getDaysToExpiry() {
        return daysToExpiry;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public BigDecimal getDiscountedPrice() {
        return discountedPrice;
    }
}
