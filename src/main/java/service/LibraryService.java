package service;

import model.*;
import strategy.*;
import observer.Observer;
import exception.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Core service class implementing all library business logic.
 * Follows Layered Architecture and uses Strategy + Observer patterns.
 * 
 * @author Manar
 * @version 1.0
 */
public class LibraryService {
    private final Map<String, Admin> admins = new HashMap<>();
    private final List<Book> books = new ArrayList<>();
    private final List<CD> cds = new ArrayList<>();
    private final List<Journal> journals = new ArrayList<>();
    private final List<User> users = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private final Observer notifier;
    private final ClockService clock;

    /**
     * Constructs a new LibraryService.
     * 
     * @param notifier the observer for sending notifications
     * @param clock time provider (for mocking in tests)
     */
    public LibraryService(Observer notifier, ClockService clock) {
        this.notifier = notifier;
        this.clock = clock;
    }

    // === Sprint 1 ===
    public boolean adminLogin(String username, String password) {
        Admin admin = admins.get(username);
        if (admin != null && admin.getPassword().equals(password)) {
            return true;
        }
        throw new InvalidCredentialsException("Invalid credentials");
    }

    public void adminLogout() {
        // Stateless design: no session to clear
    }

    public void addBook(String title, String author, String isbn) {
        books.add(new Book(title, author, isbn));
    }

    public List<Book> searchBooks(String query) {
        List<Book> results = new ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(lowerQuery) ||
                book.getAuthor().toLowerCase().contains(lowerQuery) ||
                book.getIsbn().equals(query)) {
                results.add(book);
            }
        }
        return results;
    }

    // === Sprint 2 & 4 ===
    public void borrowBook(User user, Book book) {
        validateBorrowEligibility(user);
        if (book.isBorrowed()) {
            throw new BorrowNotAllowedException("Book is already borrowed");
        }
        book.setBorrowed(true);
        user.addBorrowedItem(book);
        LocalDate dueDate = clock.getCurrentDate().plusDays(28);
        loans.add(new Loan(book, user, clock.getCurrentDate(), dueDate));
    }

    public void borrowCD(User user, CD cd) {
        validateBorrowEligibility(user);
        if (cd.isBorrowed()) {
            throw new BorrowNotAllowedException("CD is already borrowed");
        }
        cd.setBorrowed(true);
        user.addBorrowedItem(cd);
        LocalDate dueDate = clock.getCurrentDate().plusDays(7);
        loans.add(new Loan(cd, user, clock.getCurrentDate(), dueDate));
    }

    public void borrowJournal(User user, Journal journal) {
        validateBorrowEligibility(user);
        if (journal.isBorrowed()) {
            throw new BorrowNotAllowedException("Journal is already borrowed");
        }
        journal.setBorrowed(true);
        user.addBorrowedItem(journal);
        LocalDate dueDate = clock.getCurrentDate().plusDays(14);
        loans.add(new Loan(journal, user, clock.getCurrentDate(), dueDate));
    }

    private void validateBorrowEligibility(User user) {
        if (user.getFineBalance() > 0) {
            throw new BorrowNotAllowedException("Cannot borrow: unpaid fines");
        }
        for (Loan loan : loans) {
            if (loan.getUser().equals(user) && loan.isOverdue()) {
                throw new BorrowNotAllowedException("Cannot borrow: overdue items");
            }
        }
    }

    public void checkOverdueItems() {
        LocalDate today = clock.getCurrentDate();
        for (Loan loan : loans) {
            if (!loan.isOverdue() && today.isAfter(loan.getDueDate())) {
                loan.setOverdue(true);
                long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(loan.getDueDate(), today);
                FineStrategy strategy = getFineStrategy(loan.getItem());
                double fine = strategy.calculateFine((int) overdueDays);
                User user = loan.getUser();
                user.setFineBalance(user.getFineBalance() + fine);
            }
        }
    }

    private FineStrategy getFineStrategy(Object item) {
        if (item instanceof Book) return new BookFineStrategy();
        if (item instanceof CD) return new CDFineStrategy();
        if (item instanceof Journal) return new JournalFineStrategy();
        throw new IllegalArgumentException("Unsupported media type");
    }

    public void payFine(User user, double amount) {
        if (amount <= 0) return;
        double newBalance = Math.max(0, user.getFineBalance() - amount);
        user.setFineBalance(newBalance);
    }

    // === Sprint 3 ===
    public void sendReminder() {
        checkOverdueItems();
        Map<User, Integer> overdueCount = new HashMap<>();
        for (Loan loan : loans) {
            if (loan.isOverdue()) {
                overdueCount.merge(loan.getUser(), 1, Integer::sum);
            }
        }
        for (Map.Entry<User, Integer> entry : overdueCount.entrySet()) {
            String message = "You have " + entry.getValue() + " overdue item(s).";
            notifier.notify(entry.getKey(), message);
        }
    }

    // === Sprint 4 — ✅ FULLY COMPLIANT WITH US4.2 ===
    public void unregisterUser(Admin admin, User user) {
        // Only authorized admins can unregister
        if (!admins.containsKey(admin.getUsername())) {
            throw new InvalidCredentialsException("Admin not authorized");
        }

        // ✅ Users with unpaid fines cannot be unregistered
        if (user.getFineBalance() > 0) {
            throw new IllegalStateException("Cannot unregister user: unpaid fines exist");
        }

        // ✅ Users with any active loan (overdue or not) cannot be unregistered
        for (Loan loan : loans) {
            if (loan.getUser().equals(user)) {
                throw new IllegalStateException("Cannot unregister user: active loans exist");
            }
        }

        // Safe to unregister
        users.remove(user);
        loans.removeIf(loan -> loan.getUser().equals(user));
    }

    // === Sprint 5 ===
    public double getTotalFineForUser(User user) {
        return user.getFineBalance();
    }

    // Utility methods for testing
    public void addUser(User user) { users.add(user); }
    public void addAdmin(Admin admin) { admins.put(admin.getUsername(), admin); }
    public List<Book> getBooks() { return new ArrayList<>(books); }
    public List<CD> getCDs() { return new ArrayList<>(cds); }
    public List<Journal> getJournals() { return new ArrayList<>(journals); }
    public List<Loan> getLoans() { return new ArrayList<>(loans); }
}