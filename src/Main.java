import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Library library = new Library();
        boolean running = true;

        System.out.println("===== LIBRARY MANAGEMENT SYSTEM =====");

        while (running) {
            printMenu();
            int choice = readInt(sc);

            switch (choice) {
                case 1 -> addBookFlow(sc, library);
                case 2 -> addMemberFlow(sc, library);
                case 3 -> viewAllBooksFlow(library);
                case 4 -> searchBookFlow(sc, library);
                case 5 -> issueBookFlow(sc, library);
                case 6 -> returnBookFlow(sc, library);
                case 7 -> {
                    running = false;
                    System.out.println("Exiting. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter 1-7.");
            }
        }

        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n--------------------------------");
        System.out.println("1. Add Book");
        System.out.println("2. Add Member");
        System.out.println("3. View All Books");
        System.out.println("4. Search Book by Title");
        System.out.println("5. Issue Book");
        System.out.println("6. Return Book");
        System.out.println("7. Exit");
        System.out.print("Enter your choice: ");
    }

    private static void addBookFlow(Scanner sc, Library library) {
        System.out.print("Enter title: ");
        String title = sc.nextLine();
        System.out.print("Enter author: ");
        String author = sc.nextLine();
        System.out.print("Enter number of copies: ");
        int copies = readInt(sc);

        library.addBook(title, author, copies);
    }

    private static void addMemberFlow(Scanner sc, Library library) {
        System.out.print("Enter member name: ");
        String name = sc.nextLine();
        System.out.print("Enter member email: ");
        String email = sc.nextLine();

        library.addMember(name, email);
    }

    private static void viewAllBooksFlow(Library library) {
        List<Book> books = library.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library yet.");
            return;
        }
        System.out.println("\n--- All Books ---");
        for (Book b : books) {
            System.out.println(b);
        }
    }

    private static void searchBookFlow(Scanner sc, Library library) {
        System.out.print("Enter title keyword to search: ");
        String keyword = sc.nextLine();

        List<Book> results = library.searchByTitle(keyword);
        if (results.isEmpty()) {
            System.out.println("No books matched \"" + keyword + "\".");
            return;
        }
        System.out.println("\n--- Search Results ---");
        for (Book b : results) {
            System.out.println(b);
        }
    }

    private static void issueBookFlow(Scanner sc, Library library) {
        System.out.print("Enter Book ID to issue: ");
        int bookId = readInt(sc);
        System.out.print("Enter Member ID: ");
        int memberId = readInt(sc);

        library.issueBook(bookId, memberId);
    }

    private static void returnBookFlow(Scanner sc, Library library) {
        System.out.print("Enter Book ID being returned: ");
        int bookId = readInt(sc);
        System.out.print("Enter Member ID: ");
        int memberId = readInt(sc);

        library.returnBook(bookId, memberId);
    }

    private static int readInt(Scanner sc) {
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }
}