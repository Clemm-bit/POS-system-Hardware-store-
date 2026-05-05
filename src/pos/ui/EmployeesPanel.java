package pos.ui;

import pos.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class EmployeesPanel extends JPanel {

    private User loggedInUser;
    private DefaultTableModel tableModel;
    private JTable employeeTable;
    private JLabel imagePreview;
    private List<User> employeeList;
    private String selectedImagePath = null;

    public EmployeesPanel(User user) {
        this.loggedInUser = user;
        this.employeeList = loadMockEmployees();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TOP: action buttons ──────────────────────────────
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn    = new JButton("Add Employee");
        JButton removeBtn = new JButton("Remove Employee");

        styleButton(addBtn,    new Color(39, 174, 96));
        styleButton(removeBtn, new Color(192, 57, 43));

        topPanel.add(addBtn);
        topPanel.add(removeBtn);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: table ────────────────────────────────────
        String[] columns = {"ID", "Photo", "Full Name", "Username","phone","email address", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setRowHeight(65);
        employeeTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        employeeTable.getColumnModel().getColumn(1).setPreferredWidth(75);
        employeeTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        employeeTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        employeeTable.getColumnModel().getColumn(4).setPreferredWidth(150);
        employeeTable.getColumnModel().getColumn(5).setPreferredWidth(120);
        employeeTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        employeeTable.getColumnModel().getColumn(7).setPreferredWidth(70);

        // Custom renderer for profile photo column
        employeeTable.getColumnModel().getColumn(1).setCellRenderer(
            (table, value, isSelected, hasFocus, row, col) -> {
                JLabel lbl = new JLabel();
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                String src = (value != null && !value.toString().isEmpty())
                        ? value.toString() : "images/placeholder.jpg";
                ImageIcon icon = new ImageIcon(src);
                Image scaled = icon.getImage().getScaledInstance(52, 52, Image.SCALE_SMOOTH);
                lbl.setIcon(new ImageIcon(scaled));
                return lbl;
            }
        );

        // Custom renderer to colour the Role column
        employeeTable.getColumnModel().getColumn(4).setCellRenderer(
            (table, value, isSelected, hasFocus, row, col) -> {
                JLabel lbl = new JLabel(value != null ? value.toString() : "");
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Arial", Font.BOLD, 12));
                if ("manager".equals(value)) {
                    lbl.setBackground(new Color(214, 234, 248));
                    lbl.setForeground(new Color(21, 67, 96));
                } else {
                    lbl.setBackground(new Color(213, 245, 227));
                    lbl.setForeground(new Color(11, 83, 48));
                }
                return lbl;
            }
        );

        // Custom renderer to colour the Status column
        employeeTable.getColumnModel().getColumn(5).setCellRenderer(
            (table, value, isSelected, hasFocus, row, col) -> {
                JLabel lbl = new JLabel(value != null ? value.toString() : "");
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Arial", Font.BOLD, 12));
                if ("Active".equals(value)) {
                    lbl.setBackground(new Color(213, 245, 227));
                    lbl.setForeground(new Color(11, 83, 48));
                } else {
                    lbl.setBackground(new Color(250, 219, 216));
                    lbl.setForeground(new Color(114, 30, 19));
                }
                return lbl;
            }
        );

        refreshTable();
        add(new JScrollPane(employeeTable), BorderLayout.CENTER);

        // ── BOTTOM: photo preview when row selected ──────────
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        imagePreview = new JLabel();
        imagePreview.setPreferredSize(new Dimension(100, 100));
        imagePreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);
        imagePreview.setText("No selection");
        bottomPanel.add(new JLabel("Selected employee photo: "));
        bottomPanel.add(imagePreview);
        add(bottomPanel, BorderLayout.SOUTH);

        // Update preview when a row is clicked
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && employeeTable.getSelectedRow() != -1) {
                int row = employeeTable.getSelectedRow();
                Object imgVal = tableModel.getValueAt(row, 1);
                updateImagePreview(imgVal != null ? imgVal.toString() : null);
            }
        });

        // ── BUTTON ACTIONS ───────────────────────────────────
        addBtn.addActionListener(e -> showAddEmployeeDialog());
        removeBtn.addActionListener(e -> removeSelectedEmployee());
    }

    // ── ADD EMPLOYEE DIALOG ──────────────────────────────────
    private void showAddEmployeeDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                     "Add New Employee", true);
        dialog.setSize(420, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 12, 4, 12);

        JTextField fullNameField  = new JTextField();
        JTextField usernameField  = new JTextField();
        JPasswordField passField  = new JPasswordField();
        JTextField phoneField = new JTextField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleBox = new JComboBox<>(new String[]{"cashier", "manager"});
        JLabel photoLabel         = new JLabel("No photo selected");
        photoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        photoLabel.setForeground(Color.GRAY);
        JButton browseBtn = new JButton("Browse Photo");

        gbc.gridy = 0; dialog.add(new JLabel("Full Name:"), gbc);
        gbc.gridy = 1; dialog.add(fullNameField, gbc);
        gbc.gridy = 2; dialog.add(new JLabel("Username:"), gbc);
        gbc.gridy = 3; dialog.add(usernameField, gbc);
        gbc.gridy = 4; dialog.add(new JLabel("Password:"), gbc);
        gbc.gridy = 5; dialog.add(passField, gbc);
        gbc.gridy = 6;  dialog.add(new JLabel("Phone Number:"), gbc);
        gbc.gridy = 7;  dialog.add(phoneField, gbc);
        gbc.gridy = 8;  dialog.add(new JLabel("Email Address:"), gbc);
        gbc.gridy = 9;  dialog.add(emailField, gbc);
        gbc.gridy = 10; dialog.add(new JLabel("Role:"), gbc);
        gbc.gridy = 11; dialog.add(roleBox, gbc);
        gbc.gridy = 12; dialog.add(browseBtn, gbc);
        gbc.gridy = 13; dialog.add(photoLabel, gbc);

        JButton saveBtn = new JButton("Save Employee");
        styleButton(saveBtn, new Color(39, 174, 96));
        gbc.gridy = 10;
        gbc.insets = new Insets(16, 12, 12, 12);
        dialog.add(saveBtn, gbc);

        // Browse photo
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    String dest = "images/employees/" + file.getName();
                    Files.copy(file.toPath(), Paths.get(dest),
                               java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    selectedImagePath = dest;
                    photoLabel.setText(file.getName());
                    photoLabel.setForeground(new Color(39, 174, 96));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog,
                        "Could not copy image: " + ex.getMessage());
                }
            }
        });

        // Save employee
        saveBtn.addActionListener(e -> {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passField.getPassword()).trim();
            String phone    = phoneField.getText().trim();
            String email    = emailField.getText().trim();
            String role     = (String) roleBox.getSelectedItem();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.");
                return;
            }

            // Check username is not already taken
            for (User u : employeeList) {
                if (u.getUsername().equalsIgnoreCase(username)) {
                    JOptionPane.showMessageDialog(dialog,
                        "That username is already taken. Choose another.");
                    return;
                }
            }

            int newId = employeeList.size() + 1;
            User newEmployee = new User(newId, fullName, username, role, selectedImagePath,phone,email);
            employeeList.add(newEmployee);
            refreshTable();
            selectedImagePath = null;
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
        });

        dialog.setVisible(true);
    }

    // ── REMOVE EMPLOYEE ──────────────────────────────────────
    private void removeSelectedEmployee() {
        int selectedRow = employeeTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee to remove.");
            return;
        }

        User selected = employeeList.get(selectedRow);

        // Prevent manager from removing themselves
        if (selected.getUsername().equals(loggedInUser.getUsername())) {
            JOptionPane.showMessageDialog(this,
                "You cannot remove your own account.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove \"" + selected.getFullName() + "\"?\n" +
            "They will be marked as inactive and can no longer log in.",
            "Confirm Remove", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Mark as inactive instead of fully deleting
            // Replace with DB update later: UPDATE users SET is_active = 0 WHERE id = ?
            employeeList.remove(selectedRow);
            refreshTable();
            JOptionPane.showMessageDialog(this, selected.getFullName() +
                " has been removed.");
        }
    }

    // ── HELPERS ──────────────────────────────────────────────
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (User u : employeeList) {
            tableModel.addRow(new Object[]{
                u.getId(),
                u.getProfilePic(),
                u.getFullName(),
                u.getUsername(),
                u.getPhoneNumber()  != null ? u.getPhoneNumber()  : "N/A",
                u.getEmailAddress() != null ? u.getEmailAddress() : "N/A",
                u.getRole(),
                "Active"
            });
        }
    }
    
private void updateImagePreview(String path) {
        String src = (path != null && !path.isEmpty())
                ? path : "images/placeholder.jpg";
        ImageIcon icon = new ImageIcon(src);
        Image scaled = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        imagePreview.setIcon(new ImageIcon(scaled));
        imagePreview.setText("");
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(150, 34));
    }
    
private List<User> loadMockEmployees() {
        List<User> list = new ArrayList<>();
        list.add(new User(1, "Admin Manager", "admin",  "manager", null,"0712345678","admin@pos.com"));
        list.add(new User(2, "Jane Smith",    "jane",   "cashier", null,"0789567483","jane@pos.com"));
        list.add(new User(3, "Bob King",      "bob",    "cashier", null,"0783947382","bob@pos.com"));
        return list;
    }
}