public interface Borrowable {
    boolean isAvailable();
    void borrow();
    void returned();
    void setAvailable(boolean available);
}