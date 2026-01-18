package com.example.mob2041_assignment.model;

public class Cart {
    private String productId;
    private int quantity;

    public Cart(String productId) {
        this.productId = productId;
    }

    public Cart(String productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
