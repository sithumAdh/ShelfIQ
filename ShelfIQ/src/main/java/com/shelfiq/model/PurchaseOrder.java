
package com.shelfiq.model;

import java.math.BigDecimal;
import java.sql.Date;

public class PurchaseOrder {

    private int purchaseOrderId;
    private int approvedBy;
    private int supplierId;
    private Date orderDate;
    private Date expectedDeliveryDate;
    private String status;
    private BigDecimal totalAmount;

    public PurchaseOrder(
            int purchaseOrderId,
            int approvedBy,
            int supplierId,
            Date orderDate,
            Date expectedDeliveryDate,
            String status,
            BigDecimal totalAmount) {

        this.purchaseOrderId = purchaseOrderId;
        this.approvedBy = approvedBy;
        this.supplierId = supplierId;
        this.orderDate = orderDate;
        this.expectedDeliveryDate = expectedDeliveryDate;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public int getApprovedBy() {
        return approvedBy;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public Date getExpectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setApprovedBy(int approvedBy) {
        this.approvedBy = approvedBy;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public void setExpectedDeliveryDate(Date expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
