public abstract class LibraryItem {
    private final String isbn;
    private String title;
    private String author;

    public LibraryItem(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }

    public abstract String getCategory();
    public abstract boolean canBeBorrowed();

    @Override
    public String toString() {
        return "[" + isbn + "] " + title + " by " + author + " (" + getCategory() + ")";
    }
}