
package com.shelfiq.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ExpiryRecord {

    private int batchId;
    private int productId;
    private String productName;
    private String sku;
    private int currentQuantity;
    private Date expiryDate;

    public ExpiryRecord(
            int batchId,
            int productId,
            String productName,
            String sku,
            int currentQuantity,
            Date expiryDate) {

        this.batchId = batchId;
        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.currentQuantity = currentQuantity;
        this.expiryDate = expiryDate;
    }

    public int getBatchId() {
        return batchId;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    // Calculate remaining days until expiry
    public long getDaysToExpiry() {

        return ChronoUnit.DAYS.between(
            LocalDate.now(),
            expiryDate.toLocalDate()
        );
    }

    // Check whether the batch has expired
    public boolean isExpired() {
        return getDaysToExpiry() < 0;
    }

    // Check whether the batch expires within 7 days
    public boolean isExpiringSoon() {
        return getDaysToExpiry() >= 0
                && getDaysToExpiry() <= 7;
    }
}
