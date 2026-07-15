package hello;

import java.sql.*;
import java.util.Scanner;

public class Student {

    private Scanner sc = new Scanner(System.in);

    // Student signup
    private void signup() {
        System.out.print("Enter new username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO stu (username, password) VALUES (?, ?)")) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            System.out.println("✅ Signup successful. You can now login.");

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { // Duplicate entry
                System.out.println("⚠️ Username already exists. Try a different one.");
            } else {
                System.out.println("Error during signup: " + e.getMessage());
            }
        }
    }

    // Student login
    private String login() {
        System.out.print("Enter username: ");
        String username = sc.nextLine();
        System.out.print("Enter password: ");
        String password = sc.nextLine();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM stu WHERE username=? AND password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("✅ Login successful. Welcome, " + username + "!");
                return username;
            } else {
                System.out.println("❌ Invalid username or password.");
                return null;
            }

        } catch (SQLException e) {
            System.out.println("Error during login: " + e.getMessage());
            return null;
        }
    }

    // Main student menu (Signup/Login/Back)
    public void studentMenu() {
        while (true) {
            System.out.println("\n=== 🎓 Student Portal ===");
            System.out.println("1. Signup");
            System.out.println("2. Login");
            System.out.println("3. Back to Main Menu");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    signup();
                    break;
                case 2:
                    String username = login();
                    if (username != null) {
                        libraryMenu(username); // proceed to library menu after login
                    }
                    break;
                case 3:
                    return;
                default:
                    System.out.println("⚠️ Invalid choice.");
                    break;
            }
        }
    }

    // Library menu after successful login
    private void libraryMenu(String username) {
        Library library = new Library();
        library.loadBooksFromDB();

        while (true) {
            System.out.println("\n=== 📚 Library Menu ===");
            System.out.println("1. View Books");
            System.out.println("2. Search Book");
            System.out.println("3. Borrow Book");
            System.out.println("4. Return Book");
            System.out.println("5. View Recently Returned Books");
            System.out.println("6. Logout");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    library.displayBooks();
                    break;

                case 2:
                    System.out.print("Enter book title to search: ");
                    String searchTitle = sc.nextLine();
                    Book found = library.searchBook(searchTitle);
                    if (found != null)
                        System.out.println(searchTitle + (found.isAvailable() ? " (Available)" : " (Not Available)"));
                    else
                        System.out.println("❌ Book not found.");
                    break;

                case 3:
                    System.out.print("Enter book title to borrow: ");
                    String borrowTitle = sc.nextLine();
                    library.borrowBook(username, borrowTitle);
                    break;

                case 4:
                    System.out.print("Enter book title to return: ");
                    String returnTitle = sc.nextLine();
                    library.returnBook(username, returnTitle);
                    break;

                case 5:
                    library.viewRecentlyReturned();
                    break;

                case 6:
                    System.out.println("👋 Logged out successfully. Goodbye, " + username + "!");
                    return;

                default:
                    System.out.println("⚠️ Invalid choice. Try again.");
                    break;
            }
        }
    }
}