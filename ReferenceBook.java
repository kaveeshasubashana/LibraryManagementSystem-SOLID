public class ReferenceBook extends LibraryItem {
    public ReferenceBook(String isbn, String title, String author) {
        super(isbn, title, author);
    }

    @Override
    public String getCategory() { return "Reference"; }

    @Override
    public boolean canBeBorrowed() { return false; }

    @Override
    public String toString() {
        return super.toString() + " - Read Only (In Library)";
    }
}