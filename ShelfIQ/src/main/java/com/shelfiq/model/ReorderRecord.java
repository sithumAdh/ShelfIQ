
package com.shelfiq.model;

import java.math.BigDecimal;

public class ReorderRecord {

    private int productId;
    private String sku;
    private String productName;
    private BigDecimal averageDailySales;
    private BigDecimal standardDeviationSales;
    private BigDecimal serviceLevelFactor;
    private Integer leadTimeDays;
    private BigDecimal safetyStock;
    private BigDecimal reorderPoint;
    private int currentStock;

    public ReorderRecord(
            int productId,
            String sku,
            String productName,
            BigDecimal averageDailySales,
            BigDecimal standardDeviationSales,
            BigDecimal serviceLevelFactor,
            Integer leadTimeDays,
            BigDecimal safetyStock,
            BigDecimal reorderPoint,
            int currentStock) {

        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.averageDailySales = averageDailySales;
        this.standardDeviationSales = standardDeviationSales;
        this.serviceLevelFactor = serviceLevelFactor;
        this.leadTimeDays = leadTimeDays;
        this.safetyStock = safetyStock;
        this.reorderPoint = reorderPoint;
        this.currentStock = currentStock;
    }

    public int getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getAverageDailySales() {
        return averageDailySales;
    }

    public BigDecimal getStandardDeviationSales() {
        return standardDeviationSales;
    }

    public BigDecimal getServiceLevelFactor() {
        return serviceLevelFactor;
    }

    public Integer getLeadTimeDays() {
        return leadTimeDays;
    }

    public BigDecimal getSafetyStock() {
        return safetyStock;
    }

    public BigDecimal getReorderPoint() {
        return reorderPoint;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public boolean isReorderRequired() {
        return reorderPoint != null
                && BigDecimal.valueOf(currentStock)
                .compareTo(reorderPoint) <= 0;
    }
}
