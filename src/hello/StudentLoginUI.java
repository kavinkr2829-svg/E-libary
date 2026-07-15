package hello;

import javax.swing.*;
import java.awt.*;

public class StudentLoginUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private Library library = new Library();

    public StudentLoginUI() {
        setTitle("Student Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 10, 10));

        JLabel heading = new JLabel("🎓 Student Login", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("Login");
        JButton signupButton = new JButton("Signup");

        add(heading);
        add(new JLabel("Username:"));
        add(usernameField);
        add(new JLabel("Password:"));
        add(passwordField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);
        add(buttonPanel);

        loginButton.addActionListener(e -> handleLogin());
        signupButton.addActionListener(e -> handleSignup());
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try (var conn = DBHelper.getConnection();
             var ps = conn.prepareStatement("SELECT * FROM stu WHERE username=? AND password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);
            var rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "✅ Login successful!");
                new StudentDashboardUI(username).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid username or password.");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void handleSignup() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        try (var conn = DBHelper.getConnection();
             var ps = conn.prepareStatement("INSERT INTO stu (username, password) VALUES (?, ?)")) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Signup successful! You can now log in.");

        } catch (Exception ex) {
            if (ex.getMessage().contains("Duplicate")) {
                JOptionPane.showMessageDialog(this, "⚠️ Username already exists.");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }
}
