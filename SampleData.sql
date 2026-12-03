-- CS 157A - Online Bookstore: sample data
-- Run TableCreation.sql FIRST, then run this file.

USE Bookstore;


-- ---------- Catalog data (what the store starts with) ----------

INSERT INTO Administrator (AdminID, Name, Email, Password) VALUES
(1,  'Sarah Mitchell',   's.mitchell@bookstore.example.com',  'sarah123'),
(2,  'David Park',       'd.park@bookstore.example.com',      'david123'),
(3,  'Jessica Alvarez',  'j.alvarez@bookstore.example.com',   'jessica123'),
(4,  'Michael Reyes',    'm.reyes@bookstore.example.com',     'michael123'),
(5,  'Laura Bennett',    'l.bennett@bookstore.example.com',   'laura123'),
(6,  'Chris Thompson',   'c.thompson@bookstore.example.com',  'chris123'),
(7,  'Natalie Wong',     'n.wong@bookstore.example.com',      'natalie123'),
(8,  'Brian Foster',     'b.foster@bookstore.example.com',    'brian123'),
(9,  'Megan Ortiz',      'm.ortiz@bookstore.example.com',     'megan123'),
(10, 'Tyler Hughes',     't.hughes@bookstore.example.com',    'tyler123'),
(11, 'Rachel Singh',     'r.singh@bookstore.example.com',     'rachel123'),
(12, 'Jordan Lee',       'j.lee@bookstore.example.com',       'jordan123'),
(13, 'Alyssa Cruz',      'a.cruz@bookstore.example.com',      'alyssa123'),
(14, 'Nathan Gray',      'n.gray@bookstore.example.com',      'nathan123'),
(15, 'Vanessa Diaz',     'v.diaz@bookstore.example.com',      'vanessa123');


INSERT INTO Categories (CategoryID, CategoryName) VALUES
(1,  'Classics'),
(2,  'Science Fiction'),
(3,  'Fantasy'),
(4,  'Romance'),
(5,  'Young Adult'),
(6,  'Horror'),
(7,  'Mystery & Thriller'),
(8,  'History'),
(9,  'Biography & Memoir'),
(10, 'Self-Help'),
(11, 'Computer Science'),
(12, 'Business'),
(13, 'Children''s Books'),
(14, 'Poetry'),
(15, 'Cooking');

INSERT INTO Authors (AuthorID, AuthorName) VALUES
(1,  'Harper Lee'),
(2,  'George Orwell'),
(3,  'Jane Austen'),
(4,  'J.R.R. Tolkien'),
(5,  'Terry Pratchett'),
(6,  'Neil Gaiman'),
(7,  'Suzanne Collins'),
(8,  'Frank Herbert'),
(9,  'Stephen King'),
(10, 'Gillian Flynn'),
(11, 'Yuval Noah Harari'),
(12, 'Tara Westover'),
(13, 'James Clear'),
(14, 'Andrew Hunt'),
(15, 'David Thomas');

-- Book 10 (The Shining) has 0 in stock on purpose, to test "out of stock" in the app
INSERT INTO Books (BookID, Title, ISBN, Price, StockQuantity, CategoryID, AdminID) VALUES
(1,  'To Kill a Mockingbird',    '9789732005538', 14.99, 25, 1,  1),
(2,  '1984',                     '9785212310161', 12.99, 30, 2,  1),
(3,  'Animal Farm',              '9786648167206',  9.99, 18, 1,  2),
(4,  'Pride and Prejudice',      '9781555959340', 10.99, 12, 4,  2),
(5,  'The Hobbit',               '9781450181808', 13.99, 22, 3,  3),
(6,  'Good Omens',               '9782525827829', 17.99,  8, 3,  3),
(7,  'American Gods',            '9784494600571', 18.99,  6, 3,  4),
(8,  'The Hunger Games',         '9789135658676', 11.99, 40, 5,  4),
(9,  'Dune',                     '9782357438767', 16.99, 15, 2,  5),
(10, 'The Shining',              '9781614943884', 15.99,  0, 6,  5),
(11, 'Gone Girl',                '9788904761258', 14.99, 10, 7,  6),
(12, 'Sapiens',                  '9788551671832', 22.99, 14, 8,  7),
(13, 'Educated',                 '9789404033623', 18.00,  9, 9,  8),
(14, 'Atomic Habits',            '9783579484860', 27.00, 35, 10, 9),
(15, 'The Pragmatic Programmer', '9782930059990', 49.99,  5, 11, 10);

-- Many-to-many examples:
--   George Orwell (2) wrote two books (2 and 3)
--   Good Omens (6) and The Pragmatic Programmer (15) each have two authors
INSERT INTO BookAuthors (BookID, AuthorID) VALUES
(1,  1),
(2,  2),
(3,  2),
(4,  3),
(5,  4),
(6,  5),
(6,  6),
(7,  6),
(8,  7),
(9,  8),
(10, 9),
(11, 10),
(12, 11),
(13, 12),
(14, 13),
(15, 14),
(15, 15);


-- ---------- Sample customer activity (the app adds more of these) ----------

INSERT INTO Customer (CustomerID, Name, Email, Password) VALUES
(1,  'Maria Lopez',      'maria.lopez@example.com',      'maria123'),
(2,  'James Chen',       'james.chen@example.com',       'james123'),
(3,  'Aisha Patel',      'aisha.patel@example.com',      'aisha123'),
(4,  'Daniel Nguyen',    'daniel.nguyen@example.com',    'daniel123'),
(5,  'Sofia Ramirez',    'sofia.ramirez@example.com',    'sofia123'),
(6,  'Ethan Brooks',     'ethan.brooks@example.com',     'ethan123'),
(7,  'Priya Shah',       'priya.shah@example.com',       'priya123'),
(8,  'Marcus Johnson',   'marcus.johnson@example.com',   'marcus123'),
(9,  'Emily Carter',     'emily.carter@example.com',     'emily123'),
(10, 'Kevin Tran',       'kevin.tran@example.com',       'kevin123'),
(11, 'Olivia Martinez',  'olivia.martinez@example.com',  'olivia123'),
(12, 'Ryan Kim',         'ryan.kim@example.com',         'ryan123'),
(13, 'Hannah Wilson',    'hannah.wilson@example.com',    'hannah123'),
(14, 'Luis Hernandez',   'luis.hernandez@example.com',   'luis123'),
(15, 'Grace Okafor',     'grace.okafor@example.com',     'grace123');

-- One cart per customer (CustomerID is UNIQUE in Cart)
INSERT INTO Cart (CartID, CustomerID, CreatedDate) VALUES
(1,  1,  '2026-10-01 09:15:00'),
(2,  2,  '2026-10-02 14:30:00'),
(3,  3,  '2026-10-03 11:05:00'),
(4,  4,  '2026-10-05 16:45:00'),
(5,  5,  '2026-10-06 10:20:00'),
(6,  6,  '2026-10-08 19:10:00'),
(7,  7,  '2026-10-10 08:55:00'),
(8,  8,  '2026-10-12 13:40:00'),
(9,  9,  '2026-10-15 17:25:00'),
(10, 10, '2026-10-18 12:00:00'),
(11, 11, '2026-10-21 15:35:00'),
(12, 12, '2026-10-24 10:50:00'),
(13, 13, '2026-10-28 20:15:00'),
(14, 14, '2026-11-02 09:30:00'),
(15, 15, '2026-11-06 18:05:00');

-- Carts 14 and 15 are empty on purpose
INSERT INTO CartItems (CartID, BookID, Quantity) VALUES
(1,  5,  1),
(1,  9,  1),
(2,  14, 1),
(3,  4,  2),
(4,  8,  1),
(4,  2,  1),
(5,  12, 1),
(6,  15, 1),
(7,  1,  1),
(8,  7,  1),
(9,  11, 1),
(10, 6,  1),
(11, 13, 1),
(12, 3,  2),
(13, 8,  3);

-- Customers 1 and 2 have two orders each. Customers 14 and 15 have none.
INSERT INTO Orders (OrderID, CustomerID, OrderDate, OrderStatus) VALUES
(1,  1,  '2026-10-04 10:12:00', 'Delivered'),
(2,  2,  '2026-10-06 15:40:00', 'Delivered'),
(3,  3,  '2026-10-09 12:25:00', 'Delivered'),
(4,  1,  '2026-10-14 18:03:00', 'Delivered'),
(5,  5,  '2026-10-16 09:47:00', 'Delivered'),
(6,  6,  '2026-10-19 20:30:00', 'Cancelled'),
(7,  7,  '2026-10-22 11:15:00', 'Delivered'),
(8,  8,  '2026-10-25 14:55:00', 'Delivered'),
(9,  4,  '2026-10-29 16:20:00', 'Shipped'),
(10, 9,  '2026-11-01 13:05:00', 'Shipped'),
(11, 10, '2026-11-04 10:40:00', 'Shipped'),
(12, 2,  '2026-11-07 19:22:00', 'Shipped'),
(13, 11, '2026-11-10 08:58:00', 'Pending'),
(14, 12, '2026-11-13 17:45:00', 'Pending'),
(15, 13, '2026-11-15 12:10:00', 'Pending');

-- UnitPrice = what the customer paid at checkout. Order 5 got Atomic Habits
INSERT INTO OrderDetails (OrderID, BookID, Quantity, UnitPrice) VALUES
(1,  1,  1, 14.99),
(1,  2,  1, 12.99),
(2,  8,  2, 11.99),
(3,  5,  1, 13.99),
(3,  6,  1, 17.99),
(4,  10, 1, 15.99),
(5,  14, 1, 24.99),
(6,  12, 1, 22.99),
(7,  9,  1, 16.99),
(8,  3,  2,  9.99),
(9,  11, 1, 14.99),
(10, 13, 1, 18.00),
(11, 15, 1, 49.99),
(12, 7,  1, 18.99),
(13, 4,  1, 10.99),
(14, 2,  1, 12.99),
(14, 3,  1,  9.99),
(15, 1,  1, 14.99);

-- Shows the count for each row (Should be 15)
SELECT 'Customer' AS TableName, COUNT(*) AS NumRows FROM Customer
UNION ALL SELECT 'Administrator', COUNT(*) FROM Administrator
UNION ALL SELECT 'Categories',    COUNT(*) FROM Categories
UNION ALL SELECT 'Authors',       COUNT(*) FROM Authors
UNION ALL SELECT 'Books',         COUNT(*) FROM Books
UNION ALL SELECT 'BookAuthors',   COUNT(*) FROM BookAuthors
UNION ALL SELECT 'Cart',          COUNT(*) FROM Cart
UNION ALL SELECT 'CartItems',     COUNT(*) FROM CartItems
UNION ALL SELECT 'Orders',        COUNT(*) FROM Orders
UNION ALL SELECT 'OrderDetails',  COUNT(*) FROM OrderDetails;
