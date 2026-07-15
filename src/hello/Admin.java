package hello;

import java.sql.*;
import java.util.Scanner;

public class Admin {

    // Admin login method
    private boolean login() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter admin username: ");
        String username = sc.nextLine();
        System.out.print("Enter admin password: ");
        String password = sc.nextLine();

        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM ad WHERE username=? AND password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("Login successful.");
                return true;
            } else {
                System.out.println("Invalid username or password.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Error during login: " + e.getMessage());
            return false;
        }
    }

    // Admin main menu
    public void adminMenu() {
        if (!login()) return;

        Scanner sc = new Scanner(System.in);
        Library library = new Library();
        library.loadBooksFromDB();

        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. View Books");
            System.out.println("2. Add Book");
            System.out.println("3. Search Book");
            System.out.println("4. View Borrowed Books");
            System.out.println("5. View Waiting List");
            System.out.println("6. View Recently Returned Books");
//            System.out.println("7. Mark Book as Returned");
            //System.out.println("7. Return Book");
            System.out.println("7. Logout");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    library.displayBooks();
                    break;

                case 2:
                    System.out.print("Enter new book title: ");
                    String title = sc.nextLine();
                    library.addBook(title);
                    break;

                case 3:
                    System.out.print("Enter book title to search: ");
                    String searchTitle = sc.nextLine();
                    Book found = library.searchBook(searchTitle);
                    if (found != null)
                        System.out.println(searchTitle + (found.isAvailable() ? " (Available)" : " (Not Available)"));
                    else
                        System.out.println("Book not found.");
                    break;

                case 4:
                    library.viewBorrowedBooks();
                    break;

                case 5:
                    library.viewWaitingLists();
                    break;

                case 6:
                    library.viewRecentlyReturned();
                    break;

                case 7:
                    System.out.println("Admin logged out.");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
                    break;
            }
        }
    }
}