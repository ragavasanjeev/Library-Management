package library;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class LibraryService {
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private final Map<Integer, Member> members = new LinkedHashMap<>();
    private final List<Loan> loans = new ArrayList<>();
    private int nextBookId = 1;
    private int nextMemberId = 1;

    public Book addBook(String title, String author, String isbn, int copies) {
        for (Book book : books.values()) {
            if (book.getIsbn().equalsIgnoreCase(isbn.trim())) {
                throw new IllegalArgumentException("A book with that ISBN already exists.");
            }
        }
        Book book = new Book(nextBookId++, title, author, isbn, copies);
        books.put(book.getId(), book);
        return book;
    }

    public Member registerMember(String name, String email) {
        Member member = new Member(nextMemberId++, name, email);
        members.put(member.getId(), member);
        return member;
    }

    public List<Book> getBooks() {
        return new ArrayList<>(books.values());
    }

    public List<Member> getMembers() {
        return new ArrayList<>(members.values());
    }

    public List<Loan> getLoans() {
        return new ArrayList<>(loans);
    }

    public List<Book> searchBooks(String query) {
        String normalizedQuery = query.trim().toLowerCase(Locale.ROOT);
        List<Book> matches = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                    || book.getIsbn().toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
                matches.add(book);
            }
        }
        return matches;
    }

    public int getAvailableCopies(Book book) {
        int borrowedCopies = 0;
        for (Loan loan : loans) {
            if (loan.getBookId() == book.getId()) {
                borrowedCopies++;
            }
        }
        return book.getTotalCopies() - borrowedCopies;
    }

    public Loan borrowBook(int bookId, int memberId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book ID not found.");
        }
        if (!members.containsKey(memberId)) {
            throw new IllegalArgumentException("Member ID not found.");
        }
        if (getAvailableCopies(book) == 0) {
            throw new IllegalArgumentException("No copies of this book are currently available.");
        }
        LocalDate borrowedOn = LocalDate.now();
        Loan loan = new Loan(bookId, memberId, borrowedOn, borrowedOn.plusDays(14));
        loans.add(loan);
        return loan;
    }

    public boolean returnBook(int bookId, int memberId) {
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            if (loan.getBookId() == bookId && loan.getMemberId() == memberId) {
                loans.remove(i);
                return true;
            }
        }
        return false;
    }

    Book getBook(int id) {
        return books.get(id);
    }

    Member getMember(int id) {
        return members.get(id);
    }

    void restoreBook(Book book) {
        if (books.put(book.getId(), book) != null) {
            throw new IllegalArgumentException("Duplicate book ID.");
        }
        nextBookId = Math.max(nextBookId, book.getId() + 1);
    }

    void restoreMember(Member member) {
        if (members.put(member.getId(), member) != null) {
            throw new IllegalArgumentException("Duplicate member ID.");
        }
        nextMemberId = Math.max(nextMemberId, member.getId() + 1);
    }

    void restoreLoan(Loan loan) {
        loans.add(loan);
    }

    void validateRestoredData() {
        for (Loan loan : loans) {
            Book book = books.get(loan.getBookId());
            if (book == null || !members.containsKey(loan.getMemberId())) {
                throw new IllegalArgumentException("Loan refers to a missing book or member.");
            }
            if (getAvailableCopies(book) < 0) {
                throw new IllegalArgumentException("More copies are loaned out than the library owns.");
            }
        }
    }
}
