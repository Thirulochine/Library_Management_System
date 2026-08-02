# 📚 Library Management System

A simple console-based Library Management System built with **Java** and **MySQL**.
This project was built to practice core Java concepts for interview preparation.

## What This Project Does

- Add new books to the library
- Add new members
- View all books
- Search for a book by title
- Issue a book to a member (tracks due date)
- Return a book (calculates late fine automatically)
- All data is saved permanently in a MySQL database

## Technologies Used

- Java (Core Java, OOP)
- JDBC (Java Database Connectivity)
- MySQL

## Java Concepts Used

- **OOP**: Classes for Book, Member, Library
- **Encapsulation**: Private fields with getter methods
- **Custom Exceptions**: Handles errors like "Book Not Available" or "Member Not Found"
- **Collections**: ArrayList used to store book data temporarily
- **JDBC**: Connects Java to MySQL to save and fetch data
- **Transactions**: Ensures issue/return operations don't corrupt data if something fails

## How to Run This Project

### Step 1: Install MySQL
Make sure MySQL is installed on your computer.

### Step 2: Create the Database
Open MySQL Workbench and run the `setup.sql` file.
This creates the database and tables needed for the project.

### Step 3: Download JDBC Driver
Download the MySQL Connector JAR file from:
https://dev.mysql.com/downloads/connector/j/

Place it inside the `lib` folder.

### Step 4: Update Database Password
Open `DBConnection.java` and replace `your_password_here` with your actual MySQL password.

### Step 5: Add JAR to Project
If using IntelliJ or Eclipse, add the downloaded JAR file to your project's build path.

### Step 6: Run the Project
Run the `Main.java` file. A menu will appear in the console where you can:
1. Add Book
2. Add Member
3. View All Books
4. Search Book
5. Issue Book
6. Return Book
7. Exit

## Project Structure
LibraryManagementSystem/
├── src/
│   ├── Main.java
│   ├── Book.java
│   ├── Member.java
│   ├── Library.java
│   ├── DBConnection.java
│   └── exceptions/
│       ├── BookNotAvailableException.java
│       └── MemberNotFoundException.java
├── setup.sql
└── README.md

## Author
Thirulochine