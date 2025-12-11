package model;
public class Book {
    private String title;
    private String author;
    private String isbn;
    private boolean isBorrowed;

    /**
     * Constructs a new Book.
     * 
     * @param title the title of the book
     * @param author the author of the book
     * @param isbn the ISBN of the book
     */
    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.isBorrowed = false;
    }

    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public boolean isBorrowed() { return isBorrowed; }
    public void setBorrowed(boolean borrowed) { this.isBorrowed = borrowed; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Book)) return false;
        return isbn.equals(((Book) obj).isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }
}