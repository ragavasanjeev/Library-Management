package library;

import java.time.LocalDate;

public final class Loan {
    private final int bookId;
    private final int memberId;
    private final LocalDate borrowedOn;
    private final LocalDate dueOn;

    public Loan(int bookId, int memberId, LocalDate borrowedOn, LocalDate dueOn) {
        if (bookId < 1 || memberId < 1) {
            throw new IllegalArgumentException("Book and member IDs must be positive.");
        }
        if (borrowedOn == null || dueOn == null || dueOn.isBefore(borrowedOn)) {
            throw new IllegalArgumentException("Loan dates are invalid.");
        }
        this.bookId = bookId;
        this.memberId = memberId;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    public int getBookId() {
        return bookId;
    }

    public int getMemberId() {
        return memberId;
    }

    public LocalDate getBorrowedOn() {
        return borrowedOn;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }
}
