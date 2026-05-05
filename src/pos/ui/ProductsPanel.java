package pos.ui;

import pos.model.Product;
import pos.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class ProductsPanel extends JPanel {

    private User loggedInUser;
    private DefaultTableModel tableModel;
    private JTable productTable;
    private JLabel imagePreview;
    private List<Product> productList;
    private String selectedImagePath = null;

    public ProductsPanel(User user) {
        this.loggedInUser = user;
        this.productList = loadMockProducts();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TOP: action buttons ──────────────────────────────
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn    = new JButton("Add Product");
        JButton updateBtn = new JButton("Update Stock");
        JButton deleteBtn = new JButton("Delete Product");

        styleButton(addBtn,    new Color(39, 174, 96));
        styleButton(updateBtn, new Color(41, 128, 185));
        styleButton(deleteBtn, new Color(192, 57, 43));

        topPanel.add(addBtn);
        topPanel.add(updateBtn);
        topPanel.add(deleteBtn);
        add(topPanel, BorderLayout.NORTH);

        // ── CENTER: table ────────────────────────────────────
        String[] columns = {"ID", "Image", "Name", "Price (KSh)", "Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(tableModel);
        productTable.setRowHeight(60);
        productTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        productTable.getColumnModel().getColumn(4).setPreferredWidth(60);

        // Custom renderer to show images in the table
        productTable.getColumnModel().getColumn(1).setCellRenderer(
            (table, value, isSelected, hasFocus, row, col) -> {
                JLabel lbl = new JLabel();
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                if (value != null && !value.toString().isEmpty()) {
                    ImageIcon icon = new ImageIcon(value.toString());
                    Image scaled = icon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    lbl.setIcon(new ImageIcon(scaled));
                } else {
                    ImageIcon icon = new ImageIcon("images/placeholder.jpg");
                    Image scaled = icon.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
                    lbl.setIcon(new ImageIcon(scaled));
                }
                return lbl;
            }
        );

        refreshTable();
        add(new JScrollPane(productTable), BorderLayout.CENTER);

        // ── BOTTOM: image preview when row selected ──────────
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        imagePreview = new JLabel();
        imagePreview.setPreferredSize(new Dimension(100, 100));
        imagePreview.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);
        imagePreview.setText("No selection");
        bottomPanel.add(new JLabel("Selected product image: "));
        bottomPanel.add(imagePreview);
        add(bottomPanel, BorderLayout.SOUTH);

        // Update preview when a row is clicked
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && productTable.getSelectedRow() != -1) {
                int row = productTable.getSelectedRow();
                Object imgVal = tableModel.getValueAt(row, 1);
                updateImagePreview(imgVal != null ? imgVal.toString() : null);
            }
        });

        // ── BUTTON ACTIONS ───────────────────────────────────
        addBtn.addActionListener(e -> showAddProductDialog());
        updateBtn.addActionListener(e -> showUpdateStockDialog());
        deleteBtn.addActionListener(e -> deleteSelectedProduct());
    }

    // ── ADD PRODUCT DIALOG ───────────────────────────────────
    private void showAddProductDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                     "Add New Product", true);
        dialog.setSize(400, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 12, 4, 12);

        JTextField nameField  = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        JLabel imagePathLabel = new JLabel("No image selected");
        imagePathLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        imagePathLabel.setForeground(Color.GRAY);
        JButton browseBtn = new JButton("Browse Image");

        gbc.gridy = 0;
        dialog.add(new JLabel("Product Name:"), gbc);
        gbc.gridy = 1;
        dialog.add(nameField, gbc);
        gbc.gridy = 2;
        dialog.add(new JLabel("Price (KSh):"), gbc);
        gbc.gridy = 3;
        dialog.add(priceField, gbc);
        gbc.gridy = 4;
        dialog.add(new JLabel("Stock Quantity:"), gbc);
        gbc.gridy = 5;
        dialog.add(stockField, gbc);
        gbc.gridy = 6;
        dialog.add(browseBtn, gbc);
        gbc.gridy = 7;
        dialog.add(imagePathLabel, gbc);

        JButton saveBtn = new JButton("Save Product");
        styleButton(saveBtn, new Color(39, 174, 96));
        gbc.gridy = 8;
        gbc.insets = new Insets(16, 12, 12, 12);
        dialog.add(saveBtn, gbc);

        // Browse image
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            int result = chooser.showOpenDialog(dialog);
            if (result == JFileChooser.APPROVE_OPTION) {
                File file = chooser.getSelectedFile();
                try {
                    String dest = "images/products/" + file.getName();
                    Files.copy(file.toPath(), Paths.get(dest),
                               java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    selectedImagePath = dest;
                    imagePathLabel.setText(file.getName());
                    imagePathLabel.setForeground(new Color(39, 174, 96));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Could not copy image: " + ex.getMessage());
                }
            }
        });

        // Save product
        saveBtn.addActionListener(e -> {
            String name  = nameField.getText().trim();
            String price = priceField.getText().trim();
            String stock = stockField.getText().trim();

            if (name.isEmpty() || price.isEmpty() || stock.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.");
                return;
            }
            try {
                double priceVal = Double.parseDouble(price);
                int stockVal    = Integer.parseInt(stock);
                int newId       = productList.size() + 1;
                Product p = new Product(newId, name, priceVal, stockVal, selectedImagePath);
                productList.add(p);
                refreshTable();
                selectedImagePath = null;
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Product added successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Price and stock must be numbers.");
            }
        });

        dialog.setVisible(true);
    }

    // ── UPDATE STOCK DIALOG ──────────────────────────────────
    private void showUpdateStockDialog() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to update.");
            return;
        }
        Product selected = productList.get(selectedRow);
        String input = JOptionPane.showInputDialog(this,
            "Enter new stock quantity for \"" + selected.getName() + "\":",
            selected.getQuantityInStock());
        if (input == null || input.trim().isEmpty()) return;
        try {
            int newQty = Integer.parseInt(input.trim());
            // Update in list — replace with DB call later
            productList.set(selectedRow,
                new Product(selected.getId(), selected.getName(),
                            selected.getPrice(), newQty, selected.getImagePath()));
            refreshTable();
            JOptionPane.showMessageDialog(this, "Stock updated successfully!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
        }
    }

    // ── DELETE PRODUCT ───────────────────────────────────────
    private void deleteSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete.");
            return;
        }
        String name = productList.get(selectedRow).getName();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete \"" + name + "\"?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            productList.remove(selectedRow);
            refreshTable();
        }
    }

    // ── HELPERS ──────────────────────────────────────────────
    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Product p : productList) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getImagePath(),
                p.getName(),
                String.format("%.2f", p.getPrice()),
                p.getQuantityInStock()
            });
        }
    }

    private void updateImagePreview(String path) {
        String src = (path != null && !path.isEmpty()) ? path : "images/placeholder.jpg";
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
        btn.setPreferredSize(new Dimension(130, 34));
    }

    private List<Product> loadMockProducts() {
        List<Product> list = new ArrayList<>();
        list.add(new Product(1, "Bread",         50.0,  100, null));
        list.add(new Product(2, "Milk 500ml",     65.0,  80,  null));
        list.add(new Product(3, "Sugar 1kg",      120.0, 60,  null));
        list.add(new Product(4, "Eggs (tray)",    350.0, 40,  null));
        list.add(new Product(5, "Cooking Oil 1L", 220.0, 55,  null));
        return list;
    }
}