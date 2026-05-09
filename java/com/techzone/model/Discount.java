package com.techzone.model;

public class Discount {
    private int id;
    private String code;
    private long discountAmount;
    private int discountPercent;
    private boolean isActive;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public long getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(long discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        this.discountPercent = discountPercent;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // Helper method to calculate discount for a given total
    public long calculateDiscount(long orderTotal) {
        if (!isActive) return 0;
        
        long discount = 0;
        if (discountPercent > 0) {
            discount = (orderTotal * discountPercent) / 100;
        } else if (discountAmount > 0) {
            discount = discountAmount;
        }
        
        // Prevent discount from being more than the total
        return Math.min(discount, orderTotal);
    }
}
