package com.example.mob2041_assignment.model;

public class ReceiptDetail {
    private int id;
    private String receiptId, productId;
    private int quantity;
    private double price;

    public ReceiptDetail() {
    }

    public ReceiptDetail(String receiptId, String productId, int quantity, double price) {
        this.receiptId = receiptId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public ReceiptDetail(int id, String receiptId, String productId, int quantity, double price) {
        this.id = id;
        this.receiptId = receiptId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReceiptId() {
        return receiptId;
    }

    public void setReceiptId(String receiptId) {
        this.receiptId = receiptId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
