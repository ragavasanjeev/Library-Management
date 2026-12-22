package library;

public final class Book {
    private final int id;
    private final String title;
    private final String author;
    private final String isbn;
    private final int totalCopies;

    public Book(int id, String title, String author, String isbn, int totalCopies) {
        if (id < 1 || totalCopies < 1) {
            throw new IllegalArgumentException("Book ID and copy count must be positive.");
        }
        this.id = id;
        this.title = requireText(title, "Title");
        this.author = requireText(author, "Author");
        this.isbn = requireText(isbn, "ISBN");
        this.totalCopies = totalCopies;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty.");
        }
        return value.trim();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public int getTotalCopies() {
        return totalCopies;
    }
}
