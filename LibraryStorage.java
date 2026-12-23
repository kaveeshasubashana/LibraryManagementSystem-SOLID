import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

public class LibraryStorage {
    private static final String DATA_DIR = "data";
    private static final String BOOKS_FILE = DATA_DIR + "/books.txt";
    private static final String MEMBERS_FILE = DATA_DIR + "/members.txt";
    private static final String LOANS_FILE = DATA_DIR + "/loans.txt";

    public void saveAll(List<LibraryItem> items, List<Member> members, List<Loan> loans) {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));

            try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(BOOKS_FILE))) {
                for (LibraryItem item : items) {
                    String type = (item instanceof ReferenceBook) ? "REFERENCE" : "REGULAR";
                    boolean available = (item instanceof Borrowable b) && b.isAvailable();
                    writer.write(String.join("|",
                        sanitize(item.getIsbn()),
                        sanitize(item.getTitle()),
                        sanitize(item.getAuthor()),
                        type,
                        String.valueOf(available)
                    ));
                    writer.newLine();
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(MEMBERS_FILE))) {
                for (Member m : members) {
                    writer.write(String.join("|",
                        sanitize(m.getMemberId()),
                        sanitize(m.getName()),
                        sanitize(m.getEmail()),
                        sanitize(m.getMemberType())
                    ));
                    writer.newLine();
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(LOANS_FILE))) {
                for (Loan l : loans) {
                    writer.write(String.join("|",
                        sanitize(l.getLoanId()),
                        sanitize(l.getBook().getIsbn()),
                        sanitize(l.getMember().getMemberId()),
                        l.getIssueDate().toString(),
                        l.getDueDate().toString(),
                        l.getReturnDate() != null ? l.getReturnDate().toString() : "NULL",
                        String.valueOf(l.getFineAmount())
                    ));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving data locally: " + e.getMessage());
        }
    }

    public void loadAll(List<LibraryItem> items, List<Member> members, List<Loan> loans) {
        items.clear();
        members.clear();
        loans.clear();

        Path booksPath = Paths.get(BOOKS_FILE);
        if (Files.exists(booksPath)) {
            try (BufferedReader reader = Files.newBufferedReader(booksPath)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 5) {
                        if (parts[3].trim().equals("REFERENCE")) {
                            items.add(new ReferenceBook(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                        } else {
                            BorrowableBook book = new BorrowableBook(parts[0].trim(), parts[1].trim(), parts[2].trim());
                            book.setAvailable(Boolean.parseBoolean(parts[4].trim()));
                            items.add(book);
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading books: " + e.getMessage());
            }
        }

        Path membersPath = Paths.get(MEMBERS_FILE);
        if (Files.exists(membersPath)) {
            try (BufferedReader reader = Files.newBufferedReader(membersPath)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 4) {
                        members.add(new Member(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()));
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading members: " + e.getMessage());
            }
        }

        Path loansPath = Paths.get(LOANS_FILE);
        if (Files.exists(loansPath)) {
            try (BufferedReader reader = Files.newBufferedReader(loansPath)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length >= 7) {
                        LibraryItem item = findItem(items, parts[1].trim());
                        Member member = findMember(members, parts[2].trim());
                        if (item instanceof BorrowableBook book && member != null) {
                            LocalDate issueDate = LocalDate.parse(parts[3].trim());
                            LocalDate dueDate = LocalDate.parse(parts[4].trim());
                            LocalDate returnDate = parts[5].trim().equals("NULL") ? null : LocalDate.parse(parts[5].trim());
                            double fine = Double.parseDouble(parts[6].trim());
                            loans.add(new Loan(parts[0].trim(), book, member, issueDate, dueDate, returnDate, fine));
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading loans: " + e.getMessage());
            }
        }
    }

    private LibraryItem findItem(List<LibraryItem> items, String isbn) {
        for (LibraryItem i : items) {
            if (i.getIsbn().equalsIgnoreCase(isbn)) return i;
        }
        return null;
    }

    private Member findMember(List<Member> members, String memberId) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId)) return m;
        }
        return null;
    }

    private String sanitize(String value) {
        return value == null ? "" : value.trim().replace("|", "/");
    }
}