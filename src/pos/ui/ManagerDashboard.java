package pos.ui;

import pos.model.User;
import javax.swing.*;
import java.awt.*;

public class ManagerDashboard extends JFrame {

    private User loggedInUser;

    public ManagerDashboard(User user) {
        this.loggedInUser = user;

        setTitle("Manager Dashboard - " + user.getFullName());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(41, 128, 185));
        topBar.setPreferredSize(new Dimension(900, 50));
        JLabel welcomeLabel = new JLabel("  Welcome, " + user.getFullName() + "   |   Manager Dashboard");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFocusPainted(false);
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        topBar.add(welcomeLabel, BorderLayout.WEST);
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));

        tabs.addTab("Products",    new ProductsPanel(loggedInUser));
        tabs.addTab("Employees",   new EmployeesPanel(loggedInUser));
        tabs.addTab("Sales Graph", new SalesGraphPanel());

        add(tabs, BorderLayout.CENTER);
    }
}