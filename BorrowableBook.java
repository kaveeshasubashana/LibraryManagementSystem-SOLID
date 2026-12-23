public class BorrowableBook extends LibraryItem implements Borrowable {
    private boolean available;

    public BorrowableBook(String isbn, String title, String author) {
        super(isbn, title, author);
        this.available = true;
    }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public void borrow() {
        if (!available) {
            throw new IllegalStateException("Book is already borrowed: " + getTitle());
        }
        this.available = false;
    }

    @Override
    public void returned() {
        this.available = true;
    }

    @Override
    public String getCategory() { return "Regular"; }

    @Override
    public boolean canBeBorrowed() { return true; }

    @Override
    public String toString() {
        return super.toString() + " - " + (available ? "Available" : "Borrowed");
    }
}