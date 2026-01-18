package com.example.mob2041_assignment.model;

public class Receipt {
    private String id, createAt;
    private double sum;
    private Employee employee;
    private Customer customer;

    public Receipt() {
    }

    public Receipt(String createAt, double sum, Employee employee, Customer customer) {
        this.createAt = createAt;
        this.sum = sum;
        this.employee = employee;
        this.customer = customer;
    }

    public Receipt(String id, String createAt, double sum, Employee employee, Customer customer) {
        this.id = id;
        this.createAt = createAt;
        this.sum = sum;
        this.employee = employee;
        this.customer = customer;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCreateAt() {
        return createAt;
    }

    public void setCreateAt(String createAt) {
        this.createAt = createAt;
    }

    public double getSum() {
        return sum;
    }

    public void setSum(double sum) {
        this.sum = sum;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
