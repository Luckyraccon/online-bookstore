package model;

public class CartItems {

    private int cartID;
    private int bookID;
    private int quantity;

    public CartItems(int cartID, int bookID, int quantity) {

        this.cartID = cartID;
        this.bookID = bookID;
        this.quantity = quantity;
    }

    // Getters

    public int getCartID() {
        return cartID;
    }

    public int getBookID() {
        return bookID;
    }

    public int getQuantity() {
        return quantity;
    }

    // Setter

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}