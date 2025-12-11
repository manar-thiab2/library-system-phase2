package model;
public class Journal {
    private String title;
    private String publisher;
    private String issn;
    private boolean isBorrowed;

    /**
     * Constructs a new Journal.
     * 
     * @param title the journal title
     * @param publisher the publishing house
     * @param issn International Standard Serial Number
     */
    public Journal(String title, String publisher, String issn) {
        this.title = title;
        this.publisher = publisher;
        this.issn = issn;
        this.isBorrowed = false;
    }

    public String getTitle() { return title; }
    public String getPublisher() { return publisher; }
    public String getIssn() { return issn; }
    public boolean isBorrowed() { return isBorrowed; }
    public void setBorrowed(boolean borrowed) { this.isBorrowed = borrowed; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Journal)) return false;
        return issn.equals(((Journal) obj).issn);
    }

    @Override
    public int hashCode() {
        return issn.hashCode();
    }
}