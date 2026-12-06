import dao.BookDAO;
import model.Book;
import java.util.List;
import java.sql.SQLException;

public class TestBookDAO {

    public static void main(String[] args) {

        BookDAO bookDAO = new BookDAO();

        try {
            List<Book> books = bookDAO.getAllBooks();

            for (Book book : books) {
                System.out.println(
                    book.getBookID() + " | " +
                    book.getTitle() + " | " +
                    book.getPrice() + " | " +
                    book.getStockQuantity()
                );
            }

            System.out.println("Total books: " + books.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}