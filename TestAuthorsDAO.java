import dao.AuthorsDAO;
import model.Authors;
import java.sql.SQLException;
import java.util.List;

public class TestAuthorsDAO {

    public static void main(String[] args) {

        AuthorsDAO authorsDAO = new AuthorsDAO();

        int testAuthorID = 0;

        try {

            // 1. Test getAllAuthors()

            System.out.println("Testing getAllAuthors:");

            List<Authors> authors = authorsDAO.getAllAuthors();

            for (Authors author : authors) {
                printAuthor(author);
            }

            System.out.println("Total authors: " + authors.size());


            // 2. Test getAuthorByID()

            System.out.println("\nTesting getAuthorByID:");

            printAuthor(authorsDAO.getAuthorByID(2));


            // 3. Test searchAuthorsByName()

            System.out.println("\nTesting searchAuthorsByName (\"Orwell\"):");

            List<Authors> found = authorsDAO.searchAuthorsByName("Orwell");

            for (Authors author : found) {
                printAuthor(author);
            }

            System.out.println("Authors found: " + found.size());


            // 4. Test addAuthor()

            System.out.println("\nTesting addAuthor:");

            Authors newAuthor = new Authors("Test Author");

            testAuthorID = authorsDAO.addAuthor(newAuthor);

            System.out.println("Generated AuthorID: " + testAuthorID);

            printAuthor(authorsDAO.getAuthorByID(testAuthorID));


            // 5. Test updateAuthor()

            System.out.println("\nTesting updateAuthor:");

            newAuthor.setAuthorName("Test Author Updated");

            boolean updated = authorsDAO.updateAuthor(newAuthor);

            System.out.println("Author updated: " + updated);

            printAuthor(authorsDAO.getAuthorByID(testAuthorID));


        } catch (SQLException e) {

            e.printStackTrace();

        } finally {

            // 6. Test deleteAuthor() and clean up

            if (testAuthorID > 0) {

                try {

                    System.out.println("\nTesting deleteAuthor:");

                    boolean deleted = authorsDAO.deleteAuthor(testAuthorID);

                    System.out.println("Author deleted: " + deleted);

                    System.out.println("Author no longer exists: " +
                        (authorsDAO.getAuthorByID(testAuthorID) == null));

                    System.out.println("Total authors after deletion: " +
                        authorsDAO.getAllAuthors().size());

                } catch (SQLException e) {

                    e.printStackTrace();
                }
            }
        }
    }


    // Display author information

    private static void printAuthor(Authors author) {

        if (author == null) {
            System.out.println("Author not found.");
            return;
        }

        System.out.println(
            author.getAuthorID() + " | " +
            author.getAuthorName()
        );
    }
}
