package hello;

import javax.swing.*;
import java.awt.*;

public class MainUI extends JFrame {
    public MainUI() {
        setTitle("Library Management System");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 1, 10, 10));

        JButton adminButton = new JButton("Admin Login");
        JButton studentButton = new JButton("Student Portal");
        JButton exitButton = new JButton("Exit");

        add(adminButton);
        add(studentButton);
        add(exitButton);

        // Action when Student button clicked
        studentButton.addActionListener(e -> new StudentLoginUI().setVisible(true));

        // Action when Exit clicked
        exitButton.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainUI().setVisible(true));
    }
}
