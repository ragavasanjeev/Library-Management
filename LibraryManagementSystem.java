package library;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public final class LibraryManagementSystem {
    private static final Path DATA_FILE = Paths.get("data", "library-data.tsv");

    private final LibraryService library;
    private final LibraryDataStore dataStore;
    private final Scanner scanner;

    private LibraryManagementSystem(LibraryService library, LibraryDataStore dataStore,
            Scanner scanner) {
        this.library = library;
        this.dataStore = dataStore;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        LibraryDataStore dataStore = new LibraryDataStore();
        LibraryService library;
        try {
            library = dataStore.load(DATA_FILE);
        } catch (IOException e) {
            System.err.println("Could not load library data: " + e.getMessage());
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new LibraryManagementSystem(library, dataStore, scanner).run();
        }
    }

    private void run() {
        System.out.println("Welcome to the Library Management System");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ", 1, 10);
            try {
                switch (choice) {
                    case 1:
                        addBook();
                        break;
                    case 2:
                        registerMember();
                        break;
                    case 3:
                        showBooks(library.getBooks());
                        break;
                    case 4:
                        searchBooks();
                        break;
                    case 5:
                        borrowBook();
                        break;
                    case 6:
                        returnBook();
                        break;
                    case 7:
                        showMembers();
                        break;
                    case 8:
                        showLoans();
                        break;
                    case 9:
                        save();
                        break;
                    case 10:
                        save();
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        break;
                }
            } catch (IOException e) {
                System.err.println("Could not save library data: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========== Library Menu ==========");
        System.out.println("1. Add a book");
        System.out.println("2. Register a member");
        System.out.println("3. List all books");
        System.out.println("4. Search books");
        System.out.println("5. Borrow a book");
        System.out.println("6. Return a book");
        System.out.println("7. List members");
        System.out.println("8. List active loans");
        System.out.println("9. Save now");
        System.out.println("10. Save and exit");
    }

    private void addBook() throws IOException {
        Book book = library.addBook(readRequired("Book title: "), readRequired("Author: "),
                readRequired("ISBN: "), readInt("Number of copies: ", 1, Integer.MAX_VALUE));
        save();
        System.out.println("Book added. Book ID: " + book.getId());
    }

    private void registerMember() throws IOException {
        Member member = library.registerMember(readRequired("Member name: "),
                readRequired("Member email: "));
        save();
        System.out.println("Member registered. Member ID: " + member.getId());
    }

    private void searchBooks() {
        showBooks(library.searchBooks(readRequired("Enter a title, author, or ISBN: ")));
    }

    private void borrowBook() throws IOException {
        int bookId = readInt("Book ID: ", 1, Integer.MAX_VALUE);
        int memberId = readInt("Member ID: ", 1, Integer.MAX_VALUE);
        Loan loan = library.borrowBook(bookId, memberId);
        save();
        System.out.println("Book borrowed successfully. Due date: " + loan.getDueOn());
    }

    private void returnBook() throws IOException {
        int bookId = readInt("Book ID: ", 1, Integer.MAX_VALUE);
        int memberId = readInt("Member ID: ", 1, Integer.MAX_VALUE);
        if (library.returnBook(bookId, memberId)) {
            save();
            System.out.println("Book returned successfully.");
        } else {
            System.out.println("No active loan matches that book ID and member ID.");
        }
    }

    private void showBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("No matching books found.");
            return;
        }
        System.out.printf("%-6s %-30s %-24s %-18s %s%n",
                "ID", "TITLE", "AUTHOR", "ISBN", "AVAILABLE / TOTAL");
        for (Book book : books) {
            System.out.printf("%-6d %-30s %-24s %-18s %d / %d%n",
                    book.getId(), shorten(book.getTitle(), 30), shorten(book.getAuthor(), 24),
                    shorten(book.getIsbn(), 18), library.getAvailableCopies(book),
                    book.getTotalCopies());
        }
    }

    private void showMembers() {
        List<Member> members = library.getMembers();
        if (members.isEmpty()) {
            System.out.println("No members have been registered.");
            return;
        }
        System.out.printf("%-8s %-30s %s%n", "ID", "NAME", "EMAIL");
        for (Member member : members) {
            System.out.printf("%-8d %-30s %s%n",
                    member.getId(), shorten(member.getName(), 30), member.getEmail());
        }
    }

    private void showLoans() {
        List<Loan> loans = library.getLoans();
        if (loans.isEmpty()) {
            System.out.println("There are no active loans.");
            return;
        }
        System.out.printf("%-8s %-8s %-30s %-24s %-12s %-12s%n",
                "BOOK ID", "MEMBER", "BOOK", "BORROWER", "BORROWED", "DUE DATE");
        for (Loan loan : loans) {
            Book book = library.getBook(loan.getBookId());
            Member member = library.getMember(loan.getMemberId());
            System.out.printf("%-8d %-8d %-30s %-24s %-12s %-12s%n",
                    loan.getBookId(), loan.getMemberId(), shorten(book.getTitle(), 30),
                    shorten(member.getName(), 24), loan.getBorrowedOn(), loan.getDueOn());
        }
    }

    private void save() throws IOException {
        dataStore.save(DATA_FILE, library);
        System.out.println("Library data saved.");
    }

    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
                // Prompt again for invalid numeric input.
            }
            System.out.println("Enter a whole number between " + minimum + " and " + maximum + ".");
        }
    }

    private static String shorten(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
