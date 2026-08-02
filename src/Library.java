import exceptions.BookNotAvailableException;
import exceptions.MemberNotFoundException;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Library {

    private List<Book> bookCache = new ArrayList<>();

    public void addBook(String title, String author, int totalCopies) {
        String sql = "INSERT INTO books (title, author, total_copies, copies_available) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, title);
            stmt.setString(2, author);
            stmt.setInt(3, totalCopies);
            stmt.setInt(4, totalCopies);
            stmt.executeUpdate();

            System.out.println("Book added successfully: " + title);

        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
    }

    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("total_copies"),
                        rs.getInt("copies_available")
                );
                books.add(book);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching books: " + e.getMessage());
        }

        this.bookCache = books;
        return books;
    }

    public List<Book> searchByTitle(String keyword) {
        List<Book> results = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                results.add(new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("total_copies"),
                        rs.getInt("copies_available")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error searching books: " + e.getMessage());
        }

        return results;
    }

    private Book findBookById(int bookId) throws BookNotAvailableException {
        String sql = "SELECT * FROM books WHERE book_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("total_copies"),
                        rs.getInt("copies_available")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error finding book: " + e.getMessage());
        }

        throw new BookNotAvailableException("No book found with ID: " + bookId);
    }

    private boolean memberExists(int memberId) throws MemberNotFoundException {
        String sql = "SELECT * FROM members WHERE member_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, memberId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error checking member: " + e.getMessage());
        }

        throw new MemberNotFoundException("No member found with ID: " + memberId);
    }

    public void addMember(String name, String email) {
        String sql = "INSERT INTO members (name, email) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.executeUpdate();

            System.out.println("Member added successfully: " + name);

        } catch (SQLException e) {
            System.out.println("Error adding member: " + e.getMessage());
        }
    }

    public void issueBook(int bookId, int memberId) {
        try {
            Book book = findBookById(bookId);
            memberExists(memberId);

            if (book.getCopiesAvailable() <= 0) {
                throw new BookNotAvailableException(
                        "\"" + book.getTitle() + "\" has no copies available right now.");
            }

            String updateBookSql = "UPDATE books SET copies_available = copies_available - 1 WHERE book_id = ?";
            String insertTxnSql = "INSERT INTO transactions (book_id, member_id, issue_date, due_date, returned) " +
                    "VALUES (?, ?, ?, ?, false)";

            try (Connection conn = DBConnection.getConnection()) {
                conn.setAutoCommit(false);

                try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql);
                     PreparedStatement insertStmt = conn.prepareStatement(insertTxnSql)) {

                    updateStmt.setInt(1, bookId);
                    updateStmt.executeUpdate();

                    LocalDate issueDate = LocalDate.now();
                    LocalDate dueDate = issueDate.plusDays(14);

                    insertStmt.setInt(1, bookId);
                    insertStmt.setInt(2, memberId);
                    insertStmt.setDate(3, Date.valueOf(issueDate));
                    insertStmt.setDate(4, Date.valueOf(dueDate));
                    insertStmt.executeUpdate();

                    conn.commit();

                    System.out.println("Book issued: \"" + book.getTitle() + "\" to member ID " + memberId);
                    System.out.println("Due date: " + dueDate);

                } catch (SQLException e) {
                    conn.rollback();
                    System.out.println("Transaction failed, rolled back: " + e.getMessage());
                }
            }

        } catch (BookNotAvailableException | MemberNotFoundException e) {
            System.out.println("Cannot issue book: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void returnBook(int bookId, int memberId) {
        String findTxnSql = "SELECT * FROM transactions WHERE book_id = ? AND member_id = ? AND returned = false " +
                "ORDER BY issue_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int transactionId = -1;
            LocalDate dueDate = null;

            try (PreparedStatement findStmt = conn.prepareStatement(findTxnSql)) {
                findStmt.setInt(1, bookId);
                findStmt.setInt(2, memberId);
                ResultSet rs = findStmt.executeQuery();

                if (rs.next()) {
                    transactionId = rs.getInt("transaction_id");
                    dueDate = rs.getDate("due_date").toLocalDate();
                } else {
                    System.out.println("No active issue record found for this book and member.");
                    return;
                }
            }

            String updateTxnSql = "UPDATE transactions SET returned = true, return_date = ? WHERE transaction_id = ?";
            try (PreparedStatement updateTxnStmt = conn.prepareStatement(updateTxnSql)) {
                LocalDate today = LocalDate.now();
                updateTxnStmt.setDate(1, Date.valueOf(today));
                updateTxnStmt.setInt(2, transactionId);
                updateTxnStmt.executeUpdate();

                if (today.isAfter(dueDate)) {
                    long daysLate = java.time.temporal.ChronoUnit.DAYS.between(dueDate, today);
                    double fine = daysLate * 5.0;
                    System.out.println("Book returned late by " + daysLate + " day(s). Fine: ₹" + fine);
                } else {
                    System.out.println("Book returned on time. No fine.");
                }
            }

            String updateBookSql = "UPDATE books SET copies_available = copies_available + 1 WHERE book_id = ?";
            try (PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql)) {
                updateBookStmt.setInt(1, bookId);
                updateBookStmt.executeUpdate();
            }

            conn.commit();
            System.out.println("Return processed successfully.");

        } catch (SQLException e) {
            System.out.println("Error processing return: " + e.getMessage());
        }
    }
}