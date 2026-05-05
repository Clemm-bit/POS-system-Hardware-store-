package pos.ui;

import pos.model.User;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("POS System - Login");
        setSize(380, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Title label
        JLabel titleLabel = new JLabel("Point of Sale", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Username
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 1; gbc.gridwidth = 1;
        mainPanel.add(userLabel, gbc);

        usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 13));
        usernameField.setPreferredSize(new Dimension(260, 34));
        gbc.gridy = 2;
        mainPanel.add(usernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        gbc.gridy = 3;
        mainPanel.add(passLabel, gbc);

        passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
        passwordField.setPreferredSize(new Dimension(260, 34));
        gbc.gridy = 4;
        mainPanel.add(passwordField, gbc);

        // Login button
        loginButton = new JButton("Login");
        loginButton.setFont(new Font("Arial", Font.BOLD, 13));
        loginButton.setBackground(new Color(41, 128, 185));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setPreferredSize(new Dimension(260, 36));
        gbc.gridy = 5;
        mainPanel.add(loginButton, gbc);

        add(mainPanel);

        // Login button action — uses mock data for now
        loginButton.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        // MOCK DATA — replace with real DB call later
        User loggedInUser = null;

        if (username.equals("admin") && password.equals("admin123")) {
            loggedInUser = new User(1, "Admin Manager", "admin", "manager", null,"0712345678","admin@pos.com");
        } else if (username.equals("jane") && password.equals("jane123")) {
            loggedInUser = new User(2, "Jane Smith", "jane", "cashier", null,"0789567483","jane@pos.com");
        }

        if (loggedInUser == null) {
            JOptionPane.showMessageDialog(this,
                "Incorrect username or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Route based on role
        if (loggedInUser.getRole().equals("manager")) {
            new ManagerDashboard(loggedInUser).setVisible(true);
        } else {
            new CashierView(loggedInUser).setVisible(true);
        }
        this.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}