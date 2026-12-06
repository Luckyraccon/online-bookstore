import dao.BookDAO;
import model.Book;
import java.util.List;
import java.sql.SQLException;
import java.math.BigDecimal;

public class TestBookDAO {

    public static void main(String[] args) {

        BookDAO bookDAO = new BookDAO();

        try {

            // 1. Test getAllBooks()

            System.out.println("Testing getAllBooks:");

            List<Book> books = bookDAO.getAllBooks();

            for (Book book : books) {
                printBook(book);
            }

            System.out.println("Total books: " + books.size());


            // 2. Test getBookByID()

            System.out.println("\nTesting getBookByID:");

            Book book = bookDAO.getBookByID(5);

            if (book != null) {
                printBook(book);
            } else {
                System.out.println("Book not found.");
            }


            // 3. Test searchBooks()

            System.out.println("\nTesting searchBooks:");

            List<Book> searchResults = bookDAO.searchBooks("The");

            for (Book result : searchResults) {
                printBook(result);
            }

            System.out.println("Search results: " + searchResults.size());


            // 4. Test addBook()

            System.out.println("\nTesting addBook:");

            String testISBN = "9999999999999";

            // Check whether the test ISBN already exists

            for (Book existingBook : books) {
                if (testISBN.equals(existingBook.getIsbn())) {
                    System.out.println("Test ISBN already exists.");
                    return;
                }
            }

            Book newBook = new Book(
                0,
                "Test Book",
                testISBN,
                new BigDecimal("19.99"),
                10,
                1,
                1
            );

            boolean added = bookDAO.addBook(newBook);

            System.out.println("Book added: " + added);

            if (!added) {
                return;
            }


            // Find the newly created test book

            Book testBook = null;

            List<Book> testBooks = bookDAO.searchBooks("Test Book");

            for (Book result : testBooks) {
                if (testISBN.equals(result.getIsbn())) {
                    testBook = result;
                    break;
                }
            }

            if (testBook == null) {
                System.out.println("Test book not found.");
                return;
            }

            int testBookID = testBook.getBookID();

            System.out.println("Generated BookID: " + testBookID);


            try {

                // 5. Test updateBook()

                System.out.println("\nTesting updateBook:");

                testBook.setPrice(new BigDecimal("24.99"));
                testBook.setStockQuantity(20);

                boolean updated = bookDAO.updateBook(testBook);

                System.out.println("Book updated: " + updated);

                printBook(bookDAO.getBookByID(testBookID));


                // 6. Test updateStock()

                System.out.println("\nTesting updateStock:");

                boolean stockUpdated =
                    bookDAO.updateStock(testBookID, 30);

                System.out.println("Stock updated: " + stockUpdated);

                printBook(bookDAO.getBookByID(testBookID));

            } finally {

                // 7. Test deleteBook() and clean up

                System.out.println("\nTesting deleteBook:");

                boolean deleted = bookDAO.deleteBook(testBookID);

                System.out.println("Book deleted: " + deleted);

                System.out.println("Book no longer exists: " +
                    (bookDAO.getBookByID(testBookID) == null));

                System.out.println("Total books after deletion: " +
                    bookDAO.getAllBooks().size());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // Helper method for displaying book information

    private static void printBook(Book book) {

        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        System.out.println(
            book.getBookID() + " | " +
            book.getTitle() + " | " +
            book.getPrice() + " | " +
            book.getStockQuantity()
        );
    }
}