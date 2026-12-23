public interface FinePolicy {
    double calculateFine(Member member, long overdueDays);
}