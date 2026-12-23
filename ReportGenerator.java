import java.util.List;

public class ReportGenerator {
    public void printSystemReport(List<LibraryItem> items, List<Member> members, List<Loan> loans) {
        System.out.println("\n================ LIBRARY SYSTEM REPORT (SOLID) ================");
        System.out.println("--- Books (" + items.size() + ") ---");
        for (LibraryItem item : items) System.out.println(item);

        System.out.println("\n--- Members (" + members.size() + ") ---");
        for (Member m : members) System.out.println(m);

        System.out.println("\n--- Loans (" + loans.size() + ") ---");
        for (Loan l : loans) System.out.println(l);
        System.out.println("===============================================================\n");
    }
}