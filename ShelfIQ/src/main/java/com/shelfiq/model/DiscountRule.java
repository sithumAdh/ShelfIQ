
package com.shelfiq.model;

import java.math.BigDecimal;

public class DiscountRule {

    private int ruleId;
    private int categoryId;
    private int daysBeforeExpiry;
    private BigDecimal discountPercentage;

    public DiscountRule(
            int ruleId,
            int categoryId,
            int daysBeforeExpiry,
            BigDecimal discountPercentage) {

        this.ruleId = ruleId;
        this.categoryId = categoryId;
        this.daysBeforeExpiry = daysBeforeExpiry;
        this.discountPercentage = discountPercentage;
    }

    public int getRuleId() {
        return ruleId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getDaysBeforeExpiry() {
        return daysBeforeExpiry;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setDaysBeforeExpiry(int daysBeforeExpiry) {
        this.daysBeforeExpiry = daysBeforeExpiry;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }
}
