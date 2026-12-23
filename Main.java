import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Dependency Injection: High-level LoanService depends on abstractions
            NotificationService notificationService = new EmailNotification();
            LoanPolicy loanPolicy = new DefaultLoanPolicy();
            FinePolicy finePolicy = new DefaultFinePolicy();
            LibraryStorage storage = new LibraryStorage();
            ReportGenerator reportGenerator = new ReportGenerator();

            LoanService loanService = new LoanService(
                notificationService, loanPolicy, finePolicy, storage, reportGenerator
            );

            LibraryGUI gui = new LibraryGUI(loanService);
            gui.setVisible(true);
        });
    }
}