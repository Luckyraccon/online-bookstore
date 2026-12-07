# Online Bookstore Management System

## Project Overview

A Java desktop application for managing an online bookstore. Customers can search for books, manage shopping carts, and place orders. Administrators can manage bookstore records.

The project follows a three-tier architecture using Java Swing, JDBC, and MySQL.

## Requirements

- Java JDK 25
- MySQL Server 8.0
- MySQL Connector/J
- VS Code with Java extensions
- MySQL Workbench (recommended)

## Database Setup

1. Start MySQL Server.
2. Run `TableCreation.sql` to create the database and tables.
3. Run `SampleData.sql` to populate the tables.
4. Download MySQL Connector/J and place the JAR file in the `lib/` folder.

JDBC driver: https://dev.mysql.com/downloads/connector/j/

## Database Configuration
Warning: Running TableCreation.sql will delete and recreate
the existing Bookstore database.

- Database: `Bookstore`
- Host: localhost
- Port: 3306
- Username: root
- Password: Environment variable `MYSQL_PASSWORD`

Set your MySQL password in PowerShell:

```powershell
$env:MYSQL_PASSWORD = Read-Host "Enter your MySQL password" -MaskInput
```

Do not hardcode or commit your database password.

## Running the Application

Open the project folder in VS Code and allow the Java extension to compile the source files.

Run the following command from the project root in the same terminal:

```powershell
java -cp "bin;lib/*" TitlePage
```

Make sure the Java runtime is compatible with the compiled class files.

## Project Structure

- `database/`: Database connection
- `model/`: Entity classes
- `dao/`: Database operations and transactions
- `lib/`: JDBC driver
- `TableCreation.sql`: Database schema
- `SampleData.sql`: Sample data
- `TitlePage.java`: Application entry point
- Other Java files: GUI and testing