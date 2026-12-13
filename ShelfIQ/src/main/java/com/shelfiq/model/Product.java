
package com.shelfiq.model;

import java.math.BigDecimal;

public class Product {

    // Attributes
    private int productId;
    private String sku;
    private String productName;
    private BigDecimal originalPrice;
    private BigDecimal averageDailySales;
    private BigDecimal standardDeviationSales;
    private BigDecimal serviceLevelFactor;
    private Integer leadTimeDays;
    private BigDecimal safetyStock;
    private BigDecimal reorderPoint;
    private int categoryId;

    // Constructor
    public Product(
            int productId,
            String sku,
            String productName,
            BigDecimal originalPrice,
            BigDecimal averageDailySales,
            BigDecimal standardDeviationSales,
            BigDecimal serviceLevelFactor,
            Integer leadTimeDays,
            BigDecimal safetyStock,
            BigDecimal reorderPoint,
            int categoryId) {

        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.originalPrice = originalPrice;
        this.averageDailySales = averageDailySales;
        this.standardDeviationSales = standardDeviationSales;
        this.serviceLevelFactor = serviceLevelFactor;
        this.leadTimeDays = leadTimeDays;
        this.safetyStock = safetyStock;
        this.reorderPoint = reorderPoint;
        this.categoryId = categoryId;
    }

    // Getters

    public int getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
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

    public int getCategoryId() {
        return categoryId;
    }

    // Setters

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public void setAverageDailySales(BigDecimal averageDailySales) {
        this.averageDailySales = averageDailySales;
    }

    public void setStandardDeviationSales(BigDecimal standardDeviationSales) {
        this.standardDeviationSales = standardDeviationSales;
    }

    public void setServiceLevelFactor(BigDecimal serviceLevelFactor) {
        this.serviceLevelFactor = serviceLevelFactor;
    }

    public void setLeadTimeDays(Integer leadTimeDays) {
        this.leadTimeDays = leadTimeDays;
    }

    public void setSafetyStock(BigDecimal safetyStock) {
        this.safetyStock = safetyStock;
    }

    public void setReorderPoint(BigDecimal reorderPoint) {
        this.reorderPoint = reorderPoint;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
}
