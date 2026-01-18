package com.example.mob2041_assignment.model;

import java.io.Serializable;

public class Employee implements Serializable {
    private String EmployeeId, Username, Name, Password, CreateAt, Address, Phone, Email;
    private int Role, Avatar;
    private double Salary;

    public Employee() {

    }

    public Employee(String username, String name, String password, String createAt, String address, int role, double salary, int avatar, String phone, String email) {
        Username = username;
        Name = name;
        Password = password;
        CreateAt = createAt;
        Address = address;
        Role = role;
        Salary = salary;
        Avatar = avatar;
        Phone = phone;
        Email = email;
    }

    public Employee(String employeeId, String username, String name, String password, String createAt, String address, int role, double salary, int avatar, String phone, String email) {
        EmployeeId = employeeId;
        Username = username;
        Name = name;
        Password = password;
        CreateAt = createAt;
        Address = address;
        Role = role;
        Salary = salary;
        Avatar = avatar;
        Phone = phone;
        Email = email;
    }

    public String getEmployeeId() {
        return EmployeeId;
    }

    public void setEmployeeId(String employeeId) {
        EmployeeId = employeeId;
    }

    public String getUsername() {
        return Username;
    }

    public void setUsername(String username) {
        Username = username;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }

    public String getCreateAt() {
        return CreateAt;
    }

    public void setCreateAt(String createAt) {
        CreateAt = createAt;
    }

    public String getAddress() {
        return Address;
    }

    public void setAddress(String address) {
        Address = address;
    }

    public int getRole() {
        return Role;
    }

    public void setRole(int role) {
        Role = role;
    }

    public double getSalary() {
        return Salary;
    }

    public void setSalary(double salary) {
        Salary = salary;
    }

    public int getAvatar() {
        return Avatar;
    }

    public void setAvatar(int avatar) {
        Avatar = avatar;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getPhone() {
        return Phone;
    }

    public void setPhone(String phone) {
        Phone = phone;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String email) {
        Email = email;
    }
}
