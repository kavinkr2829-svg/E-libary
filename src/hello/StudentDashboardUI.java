package hello;

import javax.swing.*;
import java.awt.*;

public class StudentDashboardUI extends JFrame {
    private Library library = new Library();
    private String username;

    public StudentDashboardUI(String username) {
        this.username = username;
        library.loadBooksFromDB();

        setTitle("Welcome " + username);
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(6, 1, 10, 10));

        JButton viewBooks = new JButton("📚 View Books");
        JButton searchBook = new JButton("🔍 Search Book");
        JButton borrowBook = new JButton("📖 Borrow Book");
        JButton returnBook = new JButton("📗 Return Book");
        JButton recentlyReturned = new JButton("🕑 Recently Returned");
        JButton logout = new JButton("🚪 Logout");

        add(viewBooks);
        add(searchBook);
        add(borrowBook);
        add(returnBook);
        add(recentlyReturned);
        add(logout);

        viewBooks.addActionListener(e -> library.displayBooks());
        searchBook.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter book title:");
            if (title != null) {
                Book found = library.searchBook(title);
                JOptionPane.showMessageDialog(this,
                        found != null ?
                                title + (found.isAvailable() ? " is Available ✅" : " is Not Available ❌") :
                                "Book not found!");
            }
        });

        borrowBook.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter book title to borrow:");
            if (title != null) library.borrowBook(username, title);
        });

        returnBook.addActionListener(e -> {
            String title = JOptionPane.showInputDialog(this, "Enter book title to return:");
            if (title != null) library.returnBook(username, title);
        });

        recentlyReturned.addActionListener(e -> library.viewRecentlyReturned());
        logout.addActionListener(e -> dispose());
    }
}
