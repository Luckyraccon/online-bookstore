package model;

public class BookAuthors {

    private int bookID;
    private int authorID;

    public BookAuthors(int bookID, int authorID) {

        this.bookID = bookID;
        this.authorID = authorID;
    }

    // Getters

    public int getBookID() {
        return bookID;
    }

    public int getAuthorID() {
        return authorID;
    }
}
