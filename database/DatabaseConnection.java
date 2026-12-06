package database;

import java.sql.Connection; // connection between Java and MySQL
import java.sql.DriverManager; // responsible for creating database connection
import java.sql.SQLException; //process database oprational errors

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/Bookstore";

    private static final String USER = "root";
    // MySQL username = root

    private static final String PASSWORD = System.getenv("MYSQL_PASSWORD");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}