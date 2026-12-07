import dao.AuthorsDAO;
import dao.BookAuthorsDAO;
import model.Authors;
import model.BookAuthors;
import java.sql.SQLException;
import java.util.List;

public class TestBookAuthorsDAO {

    public static void main(String[] args) {

        BookAuthorsDAO bookAuthorsDAO = new BookAuthorsDAO();
        AuthorsDAO authorsDAO = new AuthorsDAO();

        int testAuthorID = 0;

        try {

            // 1. Test getAllBookAuthors()

            System.out.println("Testing getAllBookAuthors:");

            List<BookAuthors> links = bookAuthorsDAO.getAllBookAuthors();

            for (BookAuthors link : links) {
                System.out.println(
                    link.getBookID() + " | " + link.getAuthorID()
                );
            }

            System.out.println("Total links: " + links.size());


            // 2. Test getAuthorsByBookID()
            // Book 6 (Good Omens) has two authors

            System.out.println("\nTesting getAuthorsByBookID (book 6):");

            List<Authors> authors = bookAuthorsDAO.getAuthorsByBookID(6);

            for (Authors author : authors) {
                System.out.println(
                    author.getAuthorID() + " | " + author.getAuthorName()
                );
            }

            System.out.println("Authors found: " + authors.size());


            // 3. Test getBookIDsByAuthorID()
            // Author 2 (George Orwell) wrote books 2 and 3

            System.out.println("\nTesting getBookIDsByAuthorID (author 2):");

            System.out.println("Book IDs: " +
                bookAuthorsDAO.getBookIDsByAuthorID(2));


            // 4. Test addBookAuthor()
            // Create a temporary author and link it to book 1

            System.out.println("\nTesting addBookAuthor:");

            testAuthorID = authorsDAO.addAuthor(
                new Authors("Test Co-Author")
            );

            boolean added = bookAuthorsDAO.addBookAuthor(1, testAuthorID);

            System.out.println("Link added: " + added);

            System.out.println("Authors of book 1: " +
                bookAuthorsDAO.getAuthorsByBookID(1).size());


            // 5. Test removeBookAuthor()

            System.out.println("\nTesting removeBookAuthor:");

            boolean removed =
                bookAuthorsDAO.removeBookAuthor(1, testAuthorID);

            System.out.println("Link removed: " + removed);

            System.out.println("Authors of book 1: " +
                bookAuthorsDAO.getAuthorsByBookID(1).size());


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // 6. Clean up the temporary author
            // (the link must be removed before the author can be deleted)

            if (testAuthorID > 0) {

                try {

                    bookAuthorsDAO.removeBookAuthor(1, testAuthorID);

                    System.out.println("\nCleanup: temporary author deleted: " +
                        authorsDAO.deleteAuthor(testAuthorID));

                    System.out.println("Total links after cleanup: " +
                        bookAuthorsDAO.getAllBookAuthors().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }
}
