package com.example.mob2041_assignment.model;

import java.io.Serializable;

public class Customer implements Serializable {
    private String id, name, email, number, address;

    public Customer() {

    }

    public Customer(String id, String name, String email, String number, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.number = number;
        this.address = address;
    }

    public Customer(String name, String email, String number, String address) {
        this.name = name;
        this.email = email;
        this.number = number;
        this.address = address;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
