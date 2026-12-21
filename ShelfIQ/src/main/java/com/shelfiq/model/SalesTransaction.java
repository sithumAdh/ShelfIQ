
package com.shelfiq.model;

import java.math.BigDecimal;
import java.sql.Date;

public class SalesTransaction {

    private int saleId;
    private int batchId;
    private int recordedBy;
    private Date saleDate;
    private int quantitySold;
    private BigDecimal sellingPrice;

    // Additional display information
    private String productName;
    private String sku;

    public SalesTransaction(
            int saleId,
            int batchId,
            int recordedBy,
            Date saleDate,
            int quantitySold,
            BigDecimal sellingPrice) {

        this.saleId = saleId;
        this.batchId = batchId;
        this.recordedBy = recordedBy;
        this.saleDate = saleDate;
        this.quantitySold = quantitySold;
        this.sellingPrice = sellingPrice;
    }

    public int getSaleId() {
        return saleId;
    }

    public int getBatchId() {
        return batchId;
    }

    public int getRecordedBy() {
        return recordedBy;
    }

    public Date getSaleDate() {
        return saleDate;
    }

    public int getQuantitySold() {
        return quantitySold;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }
}
