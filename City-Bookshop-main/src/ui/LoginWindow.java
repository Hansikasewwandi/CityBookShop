package ui;

import javax.swing.*;
import java.awt.*;
import model.*;
import service.UserService;
import ui.theme.*;

/**
 * Login window using Swing
 */
public class LoginWindow extends JFrame {
    
    private UserService userService;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    
    public LoginWindow() {
        this.userService = new UserService();
        initializeUI();
    }
    
    private void initializeUI() {
        PremiumTheme.apply();

        setTitle("City Bookshop - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setResizable(false);

        // Background (premium gradient)
        GradientPanel bg = new GradientPanel(new Color(15, 23, 42), new Color(30, 64, 175));
        bg.setLayout(new GridBagLayout());

        // Card content
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("City Bookshop");
        title.setFont(PremiumTheme.h1());
        title.setForeground(PremiumTheme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Management System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(PremiumTheme.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createRigidArea(new Dimension(0, 6)));
        content.add(subtitle);
        content.add(Box.createRigidArea(new Dimension(0, 26)));

        // Form
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new GridLayout(4, 1, 0, 10));

        usernameField = PremiumTheme.textField(20);
        passwordField = PremiumTheme.passwordField(20);

        JLabel uLabel = new JLabel("Username");
        uLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uLabel.setForeground(PremiumTheme.MUTED);

        JLabel pLabel = new JLabel("Password");
        pLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pLabel.setForeground(PremiumTheme.MUTED);

        JPanel uWrap = new JPanel(new BorderLayout(0, 6));
        uWrap.setOpaque(false);
        uWrap.add(uLabel, BorderLayout.NORTH);
        uWrap.add(usernameField, BorderLayout.CENTER);

        JPanel pWrap = new JPanel(new BorderLayout(0, 6));
        pWrap.setOpaque(false);
        pWrap.add(pLabel, BorderLayout.NORTH);
        pWrap.add(passwordField, BorderLayout.CENTER);

        form.add(uWrap);
        form.add(pWrap);

        messageLabel = new JLabel(" ");
        messageLabel.setForeground(PremiumTheme.DANGER);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JButton loginButton = PremiumTheme.primaryButton("Sign in");
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());

        JPanel btnRow = new JPanel();
        btnRow.setOpaque(false);
        btnRow.setLayout(new BoxLayout(btnRow, BoxLayout.X_AXIS));
        btnRow.add(Box.createHorizontalGlue());
        btnRow.add(loginButton);
        btnRow.add(Box.createHorizontalGlue());

        content.add(form);
        content.add(Box.createRigidArea(new Dimension(0, 10)));
        content.add(messageLabel);
        content.add(Box.createRigidArea(new Dimension(0, 14)));
        content.add(btnRow);
        content.add(Box.createRigidArea(new Dimension(0, 18)));

        JLabel info = new JLabel("Default: admin/admin123  •  cashier/cash123");
        info.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.setForeground(new Color(148, 163, 184));
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(info);

        RoundedPanel card = PremiumTheme.card(content, 28);
        card.setPreferredSize(new Dimension(420, 420));

        bg.add(card);

        setContentPane(bg);
        setVisible(true);
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password");
            JOptionPane.showMessageDialog(this,
                "Please enter both username and password.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = userService.authenticate(username, password);

            if (user != null) {
                // SUCCESS MESSAGE WITH DIALOG
                messageLabel.setText("Login successful!");
                messageLabel.setForeground(new Color(39, 174, 96));

                JOptionPane.showMessageDialog(this,
                    "Welcome, " + user.getFullName() + "!\n\n" +
                    "Username: " + user.getUsername() + "\n" +
                    "Role: " + user.getUserType() + "\n\n" +
                    "Login successful. Opening dashboard...",
                    "Login Successful",
                    JOptionPane.INFORMATION_MESSAGE);

                openDashboard(user);
            } else {
                // FAILURE MESSAGE WITH DIALOG
                messageLabel.setText("Invalid username or password");
                messageLabel.setForeground(Color.RED);
                passwordField.setText("");

                JOptionPane.showMessageDialog(this,
                    "Invalid Credentials\n\n" +
                    "The username or password you entered is incorrect.\n" +
                    "Please try again.\n\n" +
                    "Default credentials:\n" +
                    "  Manager: admin / admin123\n" +
                    "  Cashier: cashier / cash123",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            // VALIDATION ERROR MESSAGE
            messageLabel.setText("Validation error");
            messageLabel.setForeground(Color.RED);

            JOptionPane.showMessageDialog(this,
                "Input Validation Error:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            // UNEXPECTED ERROR MESSAGE
            messageLabel.setText("Login error occurred");
            messageLabel.setForeground(Color.RED);

            JOptionPane.showMessageDialog(this,
                "An unexpected error occurred during login:\n" + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void openDashboard(User user) {
        SwingUtilities.invokeLater(() -> {
            if (user instanceof Manager) {
                new ManagerDashboard((Manager) user);
            } else if (user instanceof Cashier) {
                new CashierDashboard((Cashier) user);
            }
            dispose();
        });
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginWindow());
    }
}
