package hello;

public class Book {
    String title;
    boolean available;
    Book left, right;

    public Book(String title) {
        this.title = title;
        this.available = true;
        this.left = this.right = null;
    }

    public String getTitle() { return title; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}