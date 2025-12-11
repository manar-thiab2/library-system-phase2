package main;

import model.*;
import service.*;
import observer.EmailNotifier;
import java.time.LocalDate;
import java.util.Scanner;

/**
 * Simple CLI to interact with the Library System.
 * Allows manual testing of all features.
 */
public class Main {
    public static void main(String[] args) {
        // Create services
        EmailNotifier notifier = new EmailNotifier();
        ClockService clock = LocalDate::now; // Use real time
        LibraryService library = new LibraryService(notifier, clock);

        // Add admin
        Admin admin = new Admin("admin", "123");
        library.addAdmin(admin);
        System.out.println("✅ Admin added: username=admin, password=123");

        // Add user
        User user = new User("manar", "manar@test.com");
        library.addUser(user);
        System.out.println("✅ User added: username=manar, email=manar@test.com");

        Scanner scanner = new Scanner(System.in);
        String choice;

        do {
            System.out.println("\n=== Library Management System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. Add Book");
            System.out.println("3. Search Book");
            System.out.println("4. Borrow Book");
            System.out.println("5. Check Overdue Items");
            System.out.println("6. Pay Fine");
            System.out.println("7. Send Reminder");
            System.out.println("8. Unregister User");
            System.out.println("9. Exit");
            System.out.print("Choose an option: ");
            choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    try {
                        boolean success = library.adminLogin("admin", "123");
                        System.out.println(success ? "✅ Login successful" : "❌ Login failed");
                    } catch (Exception e) {
                        System.out.println("❌ Error: " + e.getMessage());
                    }
                    break;
                case "2":
                    System.out.print("Enter book title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter author: ");
                    String author = scanner.nextLine();
                    System.out.print("Enter ISBN: ");
                    String isbn = scanner.nextLine();
                    library.addBook(title, author, isbn);
                    System.out.println("✅ Book added: " + title);
                    break;
                case "3":
                    System.out.print("Search query: ");
                    String query = scanner.nextLine();
                    for (Book b : library.searchBooks(query)) {
                        System.out.println("- " + b.getTitle() + " by " + b.getAuthor() + " (ISBN: " + b.getIsbn() + ")");
                    }
                    break;
                case "4":
                    System.out.print("Enter book title to borrow: ");
                    String borrowTitle = scanner.nextLine();
                    Book bookToBorrow = null;
                    for (Book b : library.getBooks()) {
                        if (b.getTitle().equals(borrowTitle)) {
                            bookToBorrow = b;
                            break;
                        }
                    }
                    if (bookToBorrow != null) {
                        try {
                            library.borrowBook(user, bookToBorrow);
                            System.out.println("✅ Borrowed: " + bookToBorrow.getTitle());
                        } catch (Exception e) {
                            System.out.println("❌ Error: " + e.getMessage());
                        }
                    } else {
                        System.out.println("❌ Book not found");
                    }
                    break;
                case "5":
                    library.checkOverdueItems();
                    System.out.println("✅ Overdue items checked");
                    break;
                case "6":
                    System.out.print("Enter amount to pay: ");
                    double amount = Double.parseDouble(scanner.nextLine());
                    library.payFine(user, amount);
                    System.out.println("✅ Paid " + amount + " NIS. New balance: " + user.getFineBalance());
                    break;
                case "7":
                    library.sendReminder();
                    System.out.println("✅ Reminder sent. Messages recorded: " + notifier.getSentMessages().size());
                    break;
                case "8":
                    try {
                        library.unregisterUser(admin, user);
                        System.out.println("✅ User unregistered");
                    } catch (Exception e) {
                        System.out.println("❌ Error: " + e.getMessage());
                    }
                    break;
                case "9":
                    System.out.println("👋 Goodbye!");
                    break;
                default:
                    System.out.println("❌ Invalid option");
            }
        } while (!choice.equals("9"));

        scanner.close();
    }
}