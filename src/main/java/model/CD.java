package model;
public class CD {
    private String title;
    private String artist;
    private String catalogNumber;
    private boolean isBorrowed;

    /**
     * Constructs a new CD.
     * 
     * @param title the title of the CD
     * @param artist the artist or producer
     * @param catalogNumber unique catalog ID
     */
    public CD(String title, String artist, String catalogNumber) {
        this.title = title;
        this.artist = artist;
        this.catalogNumber = catalogNumber;
        this.isBorrowed = false;
    }

    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public String getCatalogNumber() { return catalogNumber; }
    public boolean isBorrowed() { return isBorrowed; }
    public void setBorrowed(boolean borrowed) { this.isBorrowed = borrowed; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CD)) return false;
        return catalogNumber.equals(((CD) obj).catalogNumber);
    }

    @Override
    public int hashCode() {
        return catalogNumber.hashCode();
    }
}