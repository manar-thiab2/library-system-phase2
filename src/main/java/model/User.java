package model;

import java.util.ArrayList;
import java.util.List;
public class User {
    private String username;
    private String email;
    private double fineBalance;
    private List<Object> borrowedItems;

    public User(String username, String email) {
        this.username = username;
        this.email = email;
        this.fineBalance = 0.0;
        this.borrowedItems = new ArrayList<>();
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public double getFineBalance() { return fineBalance; }
    public List<Object> getBorrowedItems() { return new ArrayList<>(borrowedItems); }

    public void setFineBalance(double balance) { this.fineBalance = balance; }
    public void addBorrowedItem(Object item) { borrowedItems.add(item); }
    public void removeBorrowedItem(Object item) { borrowedItems.remove(item); }
}