package com.example.mob2041_assignment.model;

import android.os.Parcelable;

import java.io.Serializable;

public class Product implements Serializable {
    private String id, name, unit, date;
    private int image, quantity;
    private double price;
    private Category category;

    public Product() {
    }

    public Product(String name, String unit, String date, int image, int quantity, double price, Category category) {
        this.name = name;
        this.unit = unit;
        this.date = date;
        this.image = image;
        this.quantity = quantity;
        this.price = price;
        this.category = category;
    }

    public Product(String id, String name, String unit, String date, int image, int quantity, double price, Category category) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.date = date;
        this.image = image;
        this.quantity = quantity;
        this.price = price;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {this.quantity = quantity; }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
