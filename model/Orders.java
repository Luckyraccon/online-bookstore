package model;

import java.time.LocalDateTime;

public class Orders {

    private int orderID;
    private int customerID;
    private LocalDateTime orderDate;
    private String orderStatus;

    public Orders(int orderID, int customerID,
                  LocalDateTime orderDate, String orderStatus) {

        this.orderID = orderID;
        this.customerID = customerID;
        this.orderDate = orderDate;
        this.orderStatus = orderStatus;
    }

    // Getters

    public int getOrderID() {
        return orderID;
    }

    public int getCustomerID() {
        return customerID;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    // Setters

    public void setCustomerID(int customerID) {
        this.customerID = customerID;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }
}