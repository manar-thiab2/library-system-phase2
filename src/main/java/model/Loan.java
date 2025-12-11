package model;

import java.time.LocalDate;

/**
 * Represents a borrowing record (loan) of a library item by a user.
 * Supports books, CDs, and journals as borrowable items.
 * 
 * @author Manar
 * @version 1.0
 */
public class Loan {
    private final Object item;
    private final User user;
    private final LocalDate borrowDate;
    private LocalDate dueDate; // Made non-final to allow test modification
    private boolean isOverdue;

    /**
     * Constructs a new loan record.
     * 
     * @param item the borrowed item (must be Book, CD, or Journal)
     * @param user the user who borrowed the item
     * @param borrowDate the date the item was borrowed
     * @param dueDate the expected return date
     */
    public Loan(Object item, User user, LocalDate borrowDate, LocalDate dueDate) {
        this.item = item;
        this.user = user;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.isOverdue = false;
    }

    /**
     * Returns the borrowed item.
     * 
     * @return the item (Book, CD, or Journal)
     */
    public Object getItem() {
        return item;
    }

    /**
     * Returns the user who borrowed the item.
     * 
     * @return the user
     */
    public User getUser() {
        return user;
    }

    /**
     * Returns the borrowing date.
     * 
     * @return the borrow date
     */
    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    /**
     * Returns the due (expected return) date.
     * 
     * @return the due date
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Sets a new due date (used in tests to simulate overdue scenarios).
     * 
     * @param dueDate the new due date
     */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Checks if the loan is overdue.
     * 
     * @return true if overdue, false otherwise
     */
    public boolean isOverdue() {
        return isOverdue;
    }

    /**
     * Marks the loan as overdue or not.
     * 
     * @param overdue true to mark as overdue
     */
    public void setOverdue(boolean overdue) {
        this.isOverdue = overdue;
    }
}