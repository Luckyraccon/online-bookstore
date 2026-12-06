
package model;

import java.math.BigDecimal;

public class Book {

    private int bookID; 
    private String title;
    private String isbn; // International Standard Book Number
    private BigDecimal price;
    private int stockQuantity;
    private int categoryID;
    private int adminID;


    public Book(int bookID, String title, String isbn,
                BigDecimal price, int stockQuantity,
                int categoryID, int adminID) {

        this.bookID = bookID;
        this.title = title;
        this.isbn = isbn;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.categoryID = categoryID;
        this.adminID = adminID;
    }

    // Getters
    public int getBookID() {
        return bookID;
    }

    public String getTitle() {
        return title;
    }

    public String getIsbn() {
        return isbn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public int getAdminID() {
        return adminID;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public void setCategoryID(int categoryID) {
        this.categoryID = categoryID;
    }

    public void setAdminID(int adminID) {
        this.adminID = adminID;
    }


}