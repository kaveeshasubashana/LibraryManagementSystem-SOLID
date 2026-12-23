import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LoanService {
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    private final NotificationService notificationService;
    private final LoanPolicy loanPolicy;
    private final FinePolicy finePolicy;
    private final LibraryStorage storage;
    private final ReportGenerator reportGenerator;

    // Dependency Injection (DIP)
    public LoanService(NotificationService notificationService,
                       LoanPolicy loanPolicy,
                       FinePolicy finePolicy,
                       LibraryStorage storage,
                       ReportGenerator reportGenerator) {
        this.notificationService = notificationService;
        this.loanPolicy = loanPolicy;
        this.finePolicy = finePolicy;
        this.storage = storage;
        this.reportGenerator = reportGenerator;

        this.storage.loadAll(items, members, loans);
        if (items.isEmpty() && members.isEmpty()) {
            seedDefaultData();
        }
    }

    private void seedDefaultData() {
        addBook(new BorrowableBook("B001", "Clean Code", "Robert C. Martin"));
        addBook(new BorrowableBook("B002", "Effective Java", "Joshua Bloch"));
        addBook(new ReferenceBook("B003", "Java Encyclopedia", "Oracle Press"));

        registerMember(new Member("M001", "Kasun Perera", "kasun@uni.lk", "STUDENT"));
        registerMember(new Member("M002", "Dr. Nimal Silva", "nimal@uni.lk", "FACULTY"));
    }

    public void addBook(LibraryItem item) {
        if (findBook(item.getIsbn()) != null) {
            throw new IllegalArgumentException("Book with ISBN " + item.getIsbn() + " already exists.");
        }
        items.add(item);
        storage.saveAll(items, members, loans);
        System.out.println("Added book: " + item.getTitle());
    }

    public void updateBook(String isbn, String newTitle, String newAuthor, boolean isReference) {
        LibraryItem existing = findBook(isbn);
        if (existing == null) throw new IllegalArgumentException("Book not found: " + isbn);

        boolean currentlyRef = existing instanceof ReferenceBook;
        if (!currentlyRef && !((Borrowable) existing).isAvailable() && isReference) {
            throw new IllegalStateException("Cannot change category while the book is currently borrowed.");
        }

        if (currentlyRef == isReference) {
            existing.setTitle(newTitle);
            existing.setAuthor(newAuthor);
        } else {
            LibraryItem replacement = isReference
                ? new ReferenceBook(isbn, newTitle, newAuthor)
                : new BorrowableBook(isbn, newTitle, newAuthor);
            items.set(items.indexOf(existing), replacement);
        }

        storage.saveAll(items, members, loans);
        System.out.println("Updated book [" + isbn + "]: " + newTitle);
    }

    public void deleteBook(String isbn) {
        LibraryItem item = findBook(isbn);
        if (item == null) throw new IllegalArgumentException("Book not found: " + isbn);
        if (item instanceof Borrowable b && !b.isAvailable()) {
            throw new IllegalStateException("Cannot delete '" + item.getTitle() + "' because it is currently borrowed.");
        }

        items.remove(item);
        loans.removeIf(l -> l.getBook().getIsbn().equalsIgnoreCase(isbn));
        storage.saveAll(items, members, loans);
        System.out.println("Deleted book: [" + isbn + "] " + item.getTitle());
    }

    public void registerMember(Member member) {
        if (findMember(member.getMemberId()) != null) {
            throw new IllegalArgumentException("Member with ID " + member.getMemberId() + " already exists.");
        }
        members.add(member);
        storage.saveAll(items, members, loans);
        System.out.println("Registered member: " + member.getName());
    }

    public void updateMember(String memberId, String newName, String newEmail, String newType) {
        Member member = findMember(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found: " + memberId);

        member.setName(newName);
        member.setEmail(newEmail);
        member.setMemberType(newType);
        storage.saveAll(items, members, loans);
        System.out.println("Updated member [" + memberId + "]: " + newName);
    }

    public void deleteMember(String memberId) {
        Member member = findMember(memberId);
        if (member == null) throw new IllegalArgumentException("Member not found: " + memberId);

        for (Loan l : loans) {
            if (l.getMember().getMemberId().equalsIgnoreCase(memberId) && l.getReturnDate() == null) {
                throw new IllegalStateException("Cannot delete '" + member.getName() + "' because they have unreturned books.");
            }
        }

        members.remove(member);
        loans.removeIf(l -> l.getMember().getMemberId().equalsIgnoreCase(memberId));
        storage.saveAll(items, members, loans);
        System.out.println("Deleted member: [" + memberId + "] " + member.getName());
    }

    public int getDefaultLoanDays(String memberType) {
        return loanPolicy.getDefaultLoanDays(new Member("", "", "", memberType));
    }

    public void borrowBook(String memberId, String isbn, int loanDays) {
        if (loanDays <= 0) throw new IllegalArgumentException("Loan period must be at least 1 day.");

        Member member = findMember(memberId);
        LibraryItem item = findBook(isbn);
        if (member == null || item == null) {
            throw new IllegalArgumentException("Invalid Member ID or Book ISBN.");
        }

        if (!(item instanceof BorrowableBook book)) {
            throw new IllegalStateException("'" + item.getTitle() + "' is a Reference Book and cannot be borrowed.");
        }

        book.borrow();

        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(loanDays);
        String loanId = "LN-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();

        loans.add(new Loan(loanId, book, member, today, dueDate));
        storage.saveAll(items, members, loans);

        System.out.println("Book issued to " + member.getName() + " for " + loanDays + " days! Due Date: " + dueDate);
        notificationService.send(
            member.getEmail(),
            "Book Borrowed: " + book.getTitle(),
            "Hi " + member.getName() + ", you borrowed '" + book.getTitle() + "' on " + today +
            " for " + loanDays + " days. Please return by " + dueDate + "."
        );
    }

    public void returnBook(String memberId, String isbn, LocalDate returnDate) {
        Loan activeLoan = null;
        for (Loan loan : loans) {
            if (loan.getMember().getMemberId().equalsIgnoreCase(memberId) &&
                loan.getBook().getIsbn().equalsIgnoreCase(isbn) &&
                loan.getReturnDate() == null) {
                activeLoan = loan;
                break;
            }
        }

        if (activeLoan == null) throw new IllegalArgumentException("No active loan found for this member and book.");

        activeLoan.setReturnDate(returnDate);
        activeLoan.getBook().returned();

        long overdueDays = ChronoUnit.DAYS.between(activeLoan.getDueDate(), returnDate);
        double fine = finePolicy.calculateFine(activeLoan.getMember(), overdueDays);
        activeLoan.setFineAmount(fine);
        storage.saveAll(items, members, loans);

        System.out.println("Book returned: " + activeLoan.getBook().getTitle() + " by " +
                           activeLoan.getMember().getName() + " | Fine: Rs." + fine);
        notificationService.send(
            activeLoan.getMember().getEmail(),
            "Book Returned: " + activeLoan.getBook().getTitle(),
            "Thank you " + activeLoan.getMember().getName() + " for returning '" +
            activeLoan.getBook().getTitle() + "' on " + returnDate + ". Total fine: Rs." + fine
        );
    }

    public void generateSystemReport() {
        reportGenerator.printSystemReport(items, members, loans);
    }

    public List<LibraryItem> getBooks() { return new ArrayList<>(items); }

    public List<LibraryItem> getAvailableBooks() {
        List<LibraryItem> available = new ArrayList<>();
        for (LibraryItem i : items) {
            if (i instanceof BorrowableBook b && b.isAvailable()) available.add(b);
        }
        return available;
    }

    public List<Member> getMembers() { return new ArrayList<>(members); }

    public List<Loan> getActiveLoans() {
        List<Loan> active = new ArrayList<>();
        for (Loan l : loans) if (l.getReturnDate() == null) active.add(l);
        return active;
    }

    public List<Loan> getReturnedLoans() {
        List<Loan> returned = new ArrayList<>();
        for (Loan l : loans) if (l.getReturnDate() != null) returned.add(l);
        return returned;
    }

    public LibraryItem findBook(String isbn) {
        if (isbn == null) return null;
        for (LibraryItem i : items) {
            if (i.getIsbn().trim().equalsIgnoreCase(isbn.trim())) return i;
        }
        return null;
    }

    public Member findMember(String memberId) {
        if (memberId == null) return null;
        for (Member m : members) {
            if (m.getMemberId().trim().equalsIgnoreCase(memberId.trim())) return m;
        }
        return null;
    }
}