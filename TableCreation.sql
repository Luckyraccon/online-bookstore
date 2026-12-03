-- Table Creation
-- Drops Tables first if tables or databse already exist so no errors pop up
-- Also deletes Sample Data so rerun that file if tables are dropped

Drop Database If Exists Bookstore;
Create Database Bookstore;
Use Bookstore;

Create Table Customer(
   CustomerID INT Primary Key Auto_Increment,
   Name VarChar(100) NOT NULL,
   Email VarChar(100) NOT NULL Unique,
   Password VarChar(50) NOT NULL
);

Create Table Administrator(
    AdminID INT Primary Key Auto_Increment,
    Name VarChar(100) NOT NULL,
    Email VarChar(100) NOT NULL Unique,
    Password VarChar(50) NOT NULL
);

Create Table Categories(
    CategoryID INT Primary Key AUTO_INCREMENT,
    CategoryName VarChar(100) NOT NULL
);

Create Table Authors (
    AuthorID INT Primary Key AUTO_INCREMENT,
    AuthorName VarChar(100) NOT NULL
);

Create table Books (
    BookID INT Primary Key AUTO_INCREMENT,
    Title VarChar(200) NOT NULL,
    ISBN Char(13) NOT NULL UNIQUE,
    Price Decimal(8,2) NOT NULL Default 0 Check (Price >= 0),
    StockQuantity INT NOT NULL Default 0 Check (StockQuantity >= 0),
    CategoryID INT NOT NULL,
    AdminID INT NOT NULL,
    Foreign Key (CategoryID) References Categories(CategoryID),
    Foreign Key (AdminID) References Administrator(AdminID)
);

Create Table BookAuthors(
    BookID INT,
    AuthorID INT,
    PRIMARY KEY (BookID, AuthorID),
    Foreign Key (BookID) References Books(BookID),
    Foreign Key (AuthorID) References Authors(AuthorID)
);

Create Table Cart(
    CartID INT Primary Key AUTO_INCREMENT,
    CustomerID INT NOT NULL Unique,
    CreatedDate DATETIME NOT NULL,
    FOREIGN KEY (CustomerID) REFERENCES Customer(CustomerID)
);

Create Table CartItems(
    CartID INT,
    BookID INT,
    Quantity INT NOT NULL,
    PRIMARY KEY(CartID, BookID),
    FOREIGN KEY (CartID) REFERENCES Cart(CartID),
    FOREIGN KEY (BookID) REFERENCES Books(BookID)
);

Create Table Orders(
    OrderID INT Primary KEY AUTO_INCREMENT,
    CustomerID INT NOT NULL,
    OrderDate DATETIME NOT NULL,
    OrderStatus VarChar(20) NOT NULL,
    FOREIGN KEY (CustomerID) REFERENCES Customer(CustomerID)
);

Create Table OrderDetails(
    OrderID INT,
    BookID INT,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(8,2) NOT NULL,
    PRIMARY KEY(OrderID, BookID),
    FOREIGN KEY (OrderID) REFERENCES Orders(OrderID),
    FOREIGN KEY (BookID) REFERENCES Books(BookID)
);


