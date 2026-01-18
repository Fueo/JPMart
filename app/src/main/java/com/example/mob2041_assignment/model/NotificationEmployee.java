package com.example.mob2041_assignment.model;

public class NotificationEmployee {
    private int notificationId;
    private String employeeId;
    private int seen; // 0 = chưa xem, 1 = đã xem

    public NotificationEmployee(int notificationId, String employeeId, int seen) {
        this.notificationId = notificationId;
        this.employeeId = employeeId;
        this.seen = seen;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public int getSeen() { return seen; }
    public void setSeen(int seen) { this.seen = seen; }
}
