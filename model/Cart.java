package model;

import java.time.LocalDateTime;

public class Cart {

    private int cartID;
    private int customerID;
    private LocalDateTime createdDate;

    public Cart(int cartID, int customerID,
                LocalDateTime createdDate) {

        this.cartID = cartID;
        this.customerID = customerID;
        this.createdDate = createdDate;
    }

    // Getters

    public int getCartID() {
        return cartID;
    }

    public int getCustomerID() {
        return customerID;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    // Setters

    public void setCustomerID(int customerID) {
        this.customerID = customerID;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }
}