package model;

import java.math.BigDecimal;

public class OrderDetails {

    private int orderID;
    private int bookID;
    private int quantity;
    private BigDecimal unitPrice;

    public OrderDetails(int orderID, int bookID,
                        int quantity, BigDecimal unitPrice) {

        this.orderID = orderID;
        this.bookID = bookID;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    // Getters

    public int getOrderID() {
        return orderID;
    }

    public int getBookID() {
        return bookID;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    // Setters

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}