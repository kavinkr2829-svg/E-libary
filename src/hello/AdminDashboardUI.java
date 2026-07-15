package hello;

import javax.swing.*;
import java.awt.*;

public class AdminDashboardUI extends JFrame {
    Library library = new Library();

    public AdminDashboardUI() {
        setTitle("Admin Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(7, 1, 10, 10));

        JButton viewBooks = new JButton("View Books");
        JButton addBook = new JButton("Add Book");
        JButton borrowed = new JButton("View Borrowed Books");
        JButton waiting = new JButton("View Waiting List");
        JButton returned = new JButton("View Recently Returned");
        JButton logout = new JButton("Logout");

        add(viewBooks);
        add(addBook);
        add(borrowed);
        add(waiting);
        add(returned);
        add(logout);

        // Action handlers
        viewBooks.addActionListener(e -> {
            library.loadBooksFromDB();
            JOptionPane.showMessageDialog(this, "Books loaded from DB (see console for now).");
        });

        addBook.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter new book title:");
            if (title != null && !title.trim().isEmpty())
                library.addBook(title);
        });

        borrowed.addActionListener(e -> library.viewBorrowedBooks());
        waiting.addActionListener(e -> library.viewWaitingLists());
        returned.addActionListener(e -> library.viewRecentlyReturned());
        logout.addActionListener(e -> dispose());
    }
}
