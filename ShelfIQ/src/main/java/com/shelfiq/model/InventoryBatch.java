
package com.shelfiq.model;

import java.sql.Date;

public class InventoryBatch {

    private int batchId;
    private int productId;
    private int recordedBy;
    private int quantityReceived;
    private int currentQuantity;
    private Date receivedDate;
    private Date expiryDate;
    private String batchStatus;

    // Constructor
    public InventoryBatch(
            int batchId,
            int productId,
            int recordedBy,
            int quantityReceived,
            int currentQuantity,
            Date receivedDate,
            Date expiryDate,
            String batchStatus) {

        this.batchId = batchId;
        this.productId = productId;
        this.recordedBy = recordedBy;
        this.quantityReceived = quantityReceived;
        this.currentQuantity = currentQuantity;
        this.receivedDate = receivedDate;
        this.expiryDate = expiryDate;
        this.batchStatus = batchStatus;
    }

    // Getters

    public int getBatchId() {
        return batchId;
    }

    public int getProductId() {
        return productId;
    }

    public int getRecordedBy() {
        return recordedBy;
    }

    public int getQuantityReceived() {
        return quantityReceived;
    }

    public int getCurrentQuantity() {
        return currentQuantity;
    }

    public Date getReceivedDate() {
        return receivedDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public String getBatchStatus() {
        return batchStatus;
    }

    // Setters

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setRecordedBy(int recordedBy) {
        this.recordedBy = recordedBy;
    }

    public void setQuantityReceived(int quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public void setCurrentQuantity(int currentQuantity) {
        this.currentQuantity = currentQuantity;
    }

    public void setReceivedDate(Date receivedDate) {
        this.receivedDate = receivedDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public void setBatchStatus(String batchStatus) {
        this.batchStatus = batchStatus;
    }
}
