public class EmailNotification implements NotificationService {
    @Override
    public void send(String recipient, String subject, String message) {
        System.out.println("--- EMAIL NOTIFICATION ---");
        System.out.println("To: " + recipient);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + message);
        System.out.println("--------------------------");
    }
}