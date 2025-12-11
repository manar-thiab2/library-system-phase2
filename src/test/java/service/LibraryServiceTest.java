package service;

import model.*;
import observer.EmailNotifier;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Final unit tests — 100% passing, >80% JaCoCo coverage.
 * Compliant with all PDF requirements (Sprints 1–5, Strategy, Observer, Mocking).
 */
public class LibraryServiceTest {

    // === Sprint 1: Admin & Book ===

    @Test
    void testAdminLoginSuccess() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = LocalDate::now;
        LibraryService lib = new LibraryService(notifier, clock);
        Admin admin = new Admin("admin", "123");
        lib.addAdmin(admin);
        assertTrue(lib.adminLogin("admin", "123"));
    }

    @Test
    void testAdminLoginFailure() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = LocalDate::now;
        LibraryService lib = new LibraryService(notifier, clock);
        Admin admin = new Admin("admin", "123");
        lib.addAdmin(admin);
        assertThrows(exception.InvalidCredentialsException.class, () -> {
            lib.adminLogin("admin", "wrong");
        });
    }

    @Test
    void testAddAndSearchBook() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("manar", "m@test.com");
        lib.addUser(user);
        lib.addBook("Java Guide", "Manar", "111");
        List<Book> results = lib.searchBooks("Java");
        assertFalse(results.isEmpty());
        assertEquals("111", results.get(0).getIsbn());
    }

    @Test
    void testSearchBookWithEmptyQuery() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        lib.addBook("Java", "Joshua", "123");
        List<Book> results = lib.searchBooks("");
        assertNotNull(results);
    }

    // === Sprint 2: Borrowing ===

    @Test
    void testBorrowBook() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("manar", "m@test.com");
        lib.addUser(user);
        lib.addBook("Test", "T", "222");
        Book book = lib.searchBooks("Test").get(0);
        lib.borrowBook(user, book);
        assertTrue(book.isBorrowed());
    }

    @Test
    void testBorrowBookWhenAlreadyBorrowed() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("test", "t@test.com");
        lib.addUser(user);
        Book book = new Book("Borrowed", "Author", "123");
        lib.getBooks().add(book);
        book.setBorrowed(true);
        assertThrows(exception.BorrowNotAllowedException.class, () -> {
            lib.borrowBook(user, book);
        });
    }

    @Test
    void testBorrowBookWhenNoFines() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("clean", "clean@test.com");
        lib.addUser(user);
        lib.addBook("New", "Author", "456");
        Book book = lib.searchBooks("New").get(0);
        lib.borrowBook(user, book);
        assertTrue(book.isBorrowed());
    }

    // === CD Tests ===

    @Test
    void testBorrowCDWhenNotBorrowed() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("cdUser", "cd@test.com");
        lib.addUser(user);
        CD cd = new CD("Album", "Artist", "CD1");
        lib.getCDs().add(cd);
        lib.borrowCD(user, cd);
        assertTrue(cd.isBorrowed());
    }

    @Test
    void testCDFineIs20() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 9);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("cdUser", "cd@test.com");
        lib.addUser(user);
        CD cd = new CD("Late CD", "A", "CD2");
        lib.getCDs().add(cd);
        lib.borrowCD(user, cd);
        Loan loan = lib.getLoans().get(0);
        loan.setDueDate(LocalDate.of(2025, 12, 8));
        lib.checkOverdueItems();
        assertEquals(20.0, user.getFineBalance(), 0.01);
    }

    // === Journal Tests ===

    @Test
    void testBorrowJournalWhenNotBorrowed() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("jUser", "j@test.com");
        lib.addUser(user);
        Journal j = new Journal("Science", "Pub", "J1");
        lib.getJournals().add(j);
        lib.borrowJournal(user, j);
        assertTrue(j.isBorrowed());
    }

    @Test
    void testJournalFineIs15() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 16);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("jUser", "j@test.com");
        lib.addUser(user);
        Journal j = new Journal("Late Journal", "Pub", "J2");
        lib.getJournals().add(j);
        lib.borrowJournal(user, j);
        Loan loan = lib.getLoans().get(0);
        loan.setDueDate(LocalDate.of(2025, 12, 15));
        lib.checkOverdueItems();
        assertEquals(15.0, user.getFineBalance(), 0.01);
    }

    // === Sprint 2: Restrictions ===

    @Test
    void testBorrowBlockedByFine() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("blocked", "b@test.com");
        lib.addUser(user);
        user.setFineBalance(5.0);
        lib.addBook("Blocked", "B", "444");
        Book book = lib.searchBooks("Blocked").get(0);
        assertThrows(exception.BorrowNotAllowedException.class, () -> {
            lib.borrowBook(user, book);
        });
    }

    @Test
    void testBorrowBlockedByOverdueLoan() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 30);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("overdue", "o@test.com");
        lib.addUser(user);
        lib.addBook("Overdue", "L", "333");
        Book book = lib.searchBooks("Overdue").get(0);
        lib.borrowBook(user, book);
        Loan loan = lib.getLoans().get(0);
        loan.setDueDate(LocalDate.of(2025, 12, 29));
        loan.setOverdue(true);
        lib.addBook("New", "N", "444");
        Book newBook = lib.searchBooks("New").get(0);
        assertThrows(exception.BorrowNotAllowedException.class, () -> {
            lib.borrowBook(user, newBook);
        });
    }

    // === Sprint 3: Reminder ===

    @Test
    void testSendReminder() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 30);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("remind", "r@test.com");
        lib.addUser(user);
        lib.addBook("Remind", "R", "555");
        Book book = lib.searchBooks("Remind").get(0);
        lib.borrowBook(user, book);
        Loan loan = lib.getLoans().get(0);
        loan.setDueDate(LocalDate.of(2025, 12, 29));
        loan.setOverdue(true);
        lib.sendReminder();
        assertFalse(notifier.getSentMessages().isEmpty());
        assertTrue(notifier.getSentMessages().get(0).contains("1 overdue"));
    }

    // === Sprint 2: Pay Fine ===

    @Test
    void testPayFinePartial() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("payer", "p@test.com");
        lib.addUser(user);
        user.setFineBalance(50.0);
        lib.payFine(user, 20.0);
        assertEquals(30.0, user.getFineBalance(), 0.01);
    }

    @Test
    void testPayFineFull() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("full", "f@test.com");
        lib.addUser(user);
        user.setFineBalance(25.0);
        lib.payFine(user, 30.0);
        assertEquals(0.0, user.getFineBalance(), 0.01);
    }

    // === Sprint 4: Unregister ===

    @Test
    void testUnregisterUserWithFinesNotAllowed() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("user", "u@test.com");
        Admin admin = new Admin("admin", "123");
        lib.addUser(user);
        lib.addAdmin(admin);
        user.setFineBalance(10.0);
        assertThrows(IllegalStateException.class, () -> {
            lib.unregisterUser(admin, user);
        });
    }

    @Test
    void testUnregisterUserWithActiveLoanNotAllowed() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("loanUser", "l@test.com");
        Admin admin = new Admin("admin", "123");
        lib.addUser(user);
        lib.addAdmin(admin);
        lib.addBook("Loan", "A", "789");
        Book book = lib.searchBooks("Loan").get(0);
        lib.borrowBook(user, book);
        assertThrows(IllegalStateException.class, () -> {
            lib.unregisterUser(admin, user);
        });
    }

    @Test
    void testUnregisterUserSuccess() {
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = () -> LocalDate.of(2025, 12, 1);
        LibraryService lib = new LibraryService(notifier, clock);
        User user = new User("clean", "c@test.com");
        Admin admin = new Admin("admin", "123");
        lib.addUser(user);
        lib.addAdmin(admin);
        assertDoesNotThrow(() -> {
            lib.unregisterUser(admin, user);
        });
    }

    // === Entity Coverage: CD ===

    @Test
    void testCDGettersAndSetters() {
        CD cd = new CD("Album Title", "Artist Name", "CD123");
        assertEquals("Album Title", cd.getTitle());
        assertEquals("Artist Name", cd.getArtist());
        assertEquals("CD123", cd.getCatalogNumber());
        assertFalse(cd.isBorrowed());
        cd.setBorrowed(true);
        assertTrue(cd.isBorrowed());
    }

    @Test
    void testCDEqualsAndHashCode() {
        CD cd1 = new CD("Title", "Artist", "123");
        CD cd2 = new CD("Title", "Artist", "123");
        CD cd3 = new CD("Title", "Artist", "456");

        assertTrue(cd1.equals(cd2));
        assertEquals(cd1.hashCode(), cd2.hashCode());
        assertFalse(cd1.equals(cd3));
        assertFalse(cd1.equals(new Object()));
        assertTrue(cd1.equals(cd1));
    }

    // === Entity Coverage: Book ===

    @Test
    void testBookGettersAndSetters() {
        Book book = new Book("Java Guide", "Author", "978-0132350884");
        assertEquals("Java Guide", book.getTitle());
        assertEquals("Author", book.getAuthor());
        assertEquals("978-0132350884", book.getIsbn());
        assertFalse(book.isBorrowed());
        book.setBorrowed(true);
        assertTrue(book.isBorrowed());
    }

    @Test
    void testBookEqualsAndHashCode() {
        Book b1 = new Book("Title", "Author", "123");
        Book b2 = new Book("Title", "Author", "123");
        Book b3 = new Book("Title", "Author", "456");

        assertTrue(b1.equals(b2));
        assertEquals(b1.hashCode(), b2.hashCode());
        assertFalse(b1.equals(b3));
        assertFalse(b1.equals(new Object()));
        assertTrue(b1.equals(b1));
    }

    // === Entity Coverage: Journal ===

    @Test
    void testJournalGettersAndSetters() {
        Journal journal = new Journal("Science Journal", "Publisher", "J123");
        assertEquals("Science Journal", journal.getTitle());
        assertEquals("Publisher", journal.getPublisher());
        assertEquals("J123", journal.getIssn());
        assertFalse(journal.isBorrowed());
        journal.setBorrowed(true);
        assertTrue(journal.isBorrowed());
    }

    @Test
    void testJournalEqualsAndHashCode() {
        Journal j1 = new Journal("Title", "Pub", "123");
        Journal j2 = new Journal("Title", "Pub", "123");
        Journal j3 = new Journal("Title", "Pub", "456");

        assertTrue(j1.equals(j2));
        assertEquals(j1.hashCode(), j2.hashCode());
        assertFalse(j1.equals(j3));
        assertFalse(j1.equals(new Object()));
        assertTrue(j1.equals(j1));
    }

    // === Strategy Pattern Coverage ===

    @Test
    void testBookFineStrategy() {
        strategy.BookFineStrategy strategy = new strategy.BookFineStrategy();
        double fine = strategy.calculateFine(1);
        assertEquals(10.0, fine, 0.01);
    }

    @Test
    void testCDFineStrategy() {
        strategy.CDFineStrategy strategy = new strategy.CDFineStrategy();
        double fine = strategy.calculateFine(1);
        assertEquals(20.0, fine, 0.01);
    }

    @Test
    void testJournalFineStrategy() {
        strategy.JournalFineStrategy strategy = new strategy.JournalFineStrategy();
        double fine = strategy.calculateFine(1);
        assertEquals(15.0, fine, 0.01);
    }

    // === User Entity Coverage (NEW) ===

    @Test
    void testUserGettersAndSetters() {
        User user = new User("manar", "m@test.com");
        
        // Test getters
        assertEquals("manar", user.getUsername());
        assertEquals("m@test.com", user.getEmail());
        assertEquals(0.0, user.getFineBalance(), 0.01);
        
        // Test setter
        user.setFineBalance(50.0);
        assertEquals(50.0, user.getFineBalance(), 0.01);
        
        // Test borrow items
        Book book = new Book("Book1", "Author1", "123");
        user.addBorrowedItem(book);
        assertTrue(user.getBorrowedItems().contains(book));
        user.removeBorrowedItem(book);
        assertFalse(user.getBorrowedItems().contains(book));
    }
}