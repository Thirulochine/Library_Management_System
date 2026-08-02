public class Book {

    private int bookId;
    private String title;
    private String author;
    private int totalCopies;
    private int copiesAvailable;

    public Book(int bookId, String title, String author, int totalCopies) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.copiesAvailable = totalCopies;
    }

    public Book(int bookId, String title, String author, int totalCopies, int copiesAvailable) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.totalCopies = totalCopies;
        this.copiesAvailable = copiesAvailable;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public int getTotalCopies() { return totalCopies; }
    public int getCopiesAvailable() { return copiesAvailable; }

    public void decreaseAvailableCopy() {
        if (copiesAvailable > 0) copiesAvailable--;
    }

    public void increaseAvailableCopy() {
        if (copiesAvailable < totalCopies) copiesAvailable++;
    }

    @Override
    public String toString() {
        return "Book ID: " + bookId +
                " | Title: " + title +
                " | Author: " + author +
                " | Available: " + copiesAvailable + "/" + totalCopies;
    }
}