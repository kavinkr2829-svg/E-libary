package hello;

import java.sql.*;
import java.util.Stack;

public class Library {
    private Book root;

    // Load books into BST from DB
    public void loadBooksFromDB() {
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM b1 ORDER BY title ASC")) {

            root = null;
            while (rs.next()) {
                Book book = new Book(rs.getString("title"));
                book.setAvailable(rs.getBoolean("availability"));
                root = insertBST(root, book);
            }

        } catch (SQLException e) {
            System.out.println("Error loading books: " + e.getMessage());
        }
    }

    private Book insertBST(Book root, Book newBook) {
        if (root == null) return newBook;
        if (newBook.getTitle().compareToIgnoreCase(root.getTitle()) < 0)
            root.left = insertBST(root.left, newBook);
        else
            root.right = insertBST(root.right, newBook);
        return root;
    }

    // Display all books
    public void displayBooks() {
        System.out.println("\n Available Books:");
        inOrderDisplay(root);
    }

    private void inOrderDisplay(Book root) {
        if (root != null) {
            inOrderDisplay(root.left);
            System.out.println("- " + root.getTitle() + (root.isAvailable() ? " (Available)" : " (Not Available)"));
            inOrderDisplay(root.right);
        }
    }

    // Search book
    public Book searchBook(String title) {
        return searchBST(root, title);
    }

    private Book searchBST(Book root, String title) {
        if (root == null) return null;
        if (root.getTitle().equalsIgnoreCase(title)) return root;
        if (title.compareToIgnoreCase(root.getTitle()) < 0)
            return searchBST(root.left, title);
        return searchBST(root.right, title);
    }

    // Add book (Admin)
    public void addBook(String title) {
        try (Connection conn = DBHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO b1 (title, availability) VALUES (?, TRUE)")) {
            ps.setString(1, title);
            ps.executeUpdate();
            System.out.println("Book added: " + title);
        } catch (SQLException e) {
            System.out.println("Error adding book: " + e.getMessage());
        }
        loadBooksFromDB();
    }

    // Borrow book (Student)
    public void borrowBook(String studentName, String title) {
        try (Connection conn = DBHelper.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement("SELECT availability FROM b1 WHERE title = ?");
            checkStmt.setString(1, title);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                boolean available = rs.getBoolean("availability");
                if (available) {
                    // Borrow book
                    PreparedStatement updateStmt = conn.prepareStatement(
                            "UPDATE b1 SET availability = FALSE WHERE title = ?");
                    updateStmt.setString(1, title);
                    updateStmt.executeUpdate();

                    PreparedStatement insertStmt = conn.prepareStatement(
                            "INSERT INTO borrowed_books (student_username, book_title) VALUES (?, ?)");
                    insertStmt.setString(1, studentName);
                    insertStmt.setString(2, title);
                    insertStmt.executeUpdate();

                    System.out.println(studentName + " borrowed: " + title);
                } else {
                    // Add to waiting list
                    PreparedStatement waitStmt = conn.prepareStatement(
                            "INSERT INTO waiting_list (book_title, student_username) VALUES (?, ?)");
                    waitStmt.setString(1, title);
                    waitStmt.setString(2, studentName);
                    waitStmt.executeUpdate();
                    System.out.println("Book not available. " + studentName + " added to waiting list for " + title);
                }
            } else {
                System.out.println("Book not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error borrowing book: " + e.getMessage());
        }
        loadBooksFromDB();
    }

    // ✅ Return Book — fully refined version
    public void returnBook(String studentName, String title) {
        try (Connection conn = DBHelper.getConnection()) {
            // 1️⃣ Remove from borrowed list
            PreparedStatement deleteStmt = conn.prepareStatement(
                    "DELETE FROM borrowed_books WHERE student_username=? AND book_title=?");
            deleteStmt.setString(1, studentName);
            deleteStmt.setString(2, title);
            int rows = deleteStmt.executeUpdate();

            if (rows == 0) {
                System.out.println("No record found for " + studentName + " borrowing " + title);
                return;
            }

            // 2️⃣ Push returned book into stack table
            PreparedStatement insertReturn = conn.prepareStatement(
                    "INSERT INTO returned_books (book_title) VALUES (?)");
            insertReturn.setString(1, title);
            insertReturn.executeUpdate();

            // 3️⃣ Check waiting list
            PreparedStatement waitStmt = conn.prepareStatement(
                    "SELECT student_username FROM waiting_list WHERE book_title=? ORDER BY request_time ASC LIMIT 1");
            waitStmt.setString(1, title);
            ResultSet rs = waitStmt.executeQuery();

            if (rs.next()) {
                String nextStudent = rs.getString("student_username");

                // Assign to next waiting student
                PreparedStatement giveBook = conn.prepareStatement(
                        "INSERT INTO borrowed_books (student_username, book_title) VALUES (?, ?)");
                giveBook.setString(1, nextStudent);
                giveBook.setString(2, title);
                giveBook.executeUpdate();

                // Remove from waiting list
                PreparedStatement removeWait = conn.prepareStatement(
                        "DELETE FROM waiting_list WHERE student_username=? AND book_title=?");
                removeWait.setString(1, nextStudent);
                removeWait.setString(2, title);
                removeWait.executeUpdate();

                // Mark unavailable
                PreparedStatement markUnavailable = conn.prepareStatement(
                        "UPDATE b1 SET availability = FALSE WHERE title=?");
                markUnavailable.setString(1, title);
                markUnavailable.executeUpdate();

                System.out.println("✅ " + studentName + " returned " + title + ".");
                System.out.println("📖 Book automatically assigned to " + nextStudent + " from waiting list.");
            } else {
                // If no waiting student → mark available
                PreparedStatement markAvailable = conn.prepareStatement(
                        "UPDATE b1 SET availability = TRUE WHERE title=?");
                markAvailable.setString(1, title);
                markAvailable.executeUpdate();

                System.out.println("✅ " + studentName + " returned " + title + ".");
                System.out.println("📗 Book is now available for borrowing.");
            }

        } catch (SQLException e) {
            System.out.println("Error returning book: " + e.getMessage());
        }
        loadBooksFromDB();
    }
    // View borrowed books
    public void viewBorrowedBooks() {
        System.out.println("\n📘 Borrowed Books:");
        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM borrowed_books ORDER BY borrow_date DESC")) {

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println("- " + rs.getString("student_username") +
                        " borrowed '" + rs.getString("book_title") +
                        "' on " + rs.getTimestamp("borrow_date"));
            }
            if (!found) System.out.println("No books currently borrowed.");

        } catch (SQLException e) {
            System.out.println("Error fetching borrowed books: " + e.getMessage());
        }
    }

    // ✅ View recently returned books (Stack)
    public void viewRecentlyReturned() {
        System.out.println("\n📗 Recently Returned Books (Stack - Latest on top):");

        Stack<String> stack = new Stack<>();

        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT book_title FROM returned_books ORDER BY return_date DESC")) {

            while (rs.next()) {
                stack.push(rs.getString("book_title"));
            }

            if (stack.isEmpty()) {
                System.out.println("No books have been returned yet.");
                return;
            }

            int count = 1;
            while (!stack.isEmpty()) {
                System.out.println(count++ + ". " + stack.pop());
            }

        } catch (SQLException e) {
            System.out.println("Error viewing returned books: " + e.getMessage());
        }
    }

    // View waiting lists (Queue)
    public void viewWaitingLists() {
        System.out.println("\n📚 Waiting Lists by Book:");

        try (Connection conn = DBHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT book_title, student_username, request_time FROM waiting_list ORDER BY book_title, request_time ASC")) {

            String currentBook = "";
            boolean found = false;

            while (rs.next()) {
                found = true;
                String book = rs.getString("book_title");
                String student = rs.getString("student_username");

                if (!book.equals(currentBook)) {
                    currentBook = book;
                    System.out.println("\n📖 " + book + " →");
                }

                System.out.println("   - " + student);
            }

            if (!found)
                System.out.println("No students in any waiting list.");

        } catch (SQLException e) {
            System.out.println("Error viewing waiting list: " + e.getMessage());
        }
    }
}

