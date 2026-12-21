
package com.shelfiq.model;

import java.math.BigDecimal;

public class PurchaseOrderItem {

    private int poItemId;
    private int purchaseOrderId;
    private int productId;
    private int quantityOrdered;
    private BigDecimal unitPrice;

    public PurchaseOrderItem(
            int poItemId,
            int purchaseOrderId,
            int productId,
            int quantityOrdered,
            BigDecimal unitPrice) {

        this.poItemId = poItemId;
        this.purchaseOrderId = purchaseOrderId;
        this.productId = productId;
        this.quantityOrdered = quantityOrdered;
        this.unitPrice = unitPrice;
    }

    public int getPoItemId() {
        return poItemId;
    }

    public int getPurchaseOrderId() {
        return purchaseOrderId;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantityOrdered() {
        return quantityOrdered;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setPurchaseOrderId(int purchaseOrderId) {
        this.purchaseOrderId = purchaseOrderId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public void setQuantityOrdered(int quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
