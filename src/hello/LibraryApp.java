package hello;

import javax.swing.*;
import java.awt.*;

public class LibraryApp extends JFrame {
    public LibraryApp() {
        setTitle("Library Management System");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        JButton adminButton = new JButton("Admin Login");
        JButton studentButton = new JButton("Student Portal");
        JButton exitButton = new JButton("Exit");

        add(title);
        add(adminButton);
        add(studentButton);
        add(exitButton);

        adminButton.addActionListener(e -> new AdminLoginUI().setVisible(true));
        studentButton.addActionListener(e -> new StudentLoginUI().setVisible(true));
        exitButton.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().setVisible(true));
    }
}
