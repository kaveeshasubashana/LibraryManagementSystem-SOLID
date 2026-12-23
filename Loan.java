import java.time.LocalDate;

public class Loan {
    private final String loanId;
    private final BorrowableBook book;
    private final Member member;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;

    public Loan(String loanId, BorrowableBook book, Member member, LocalDate issueDate, LocalDate dueDate) {
        this.loanId = loanId;
        this.book = book;
        this.member = member;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
    }

    public Loan(String loanId, BorrowableBook book, Member member, LocalDate issueDate, LocalDate dueDate,
                LocalDate returnDate, double fineAmount) {
        this(loanId, book, member, issueDate, dueDate);
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public String getLoanId() { return loanId; }
    public BorrowableBook getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFineAmount() { return fineAmount; }

    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }

    @Override
    public String toString() {
        return "Loan[" + loanId + "] Book: " + book.getTitle() + " | Member: " + member.getName() +
               " | Borrowed: " + issueDate + " | Due: " + dueDate +
               " | Returned: " + (returnDate != null ? returnDate : "Active") +
               " | Fine: Rs." + fineAmount;
    }
}