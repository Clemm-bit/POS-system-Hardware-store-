package pos.ui;

import pos.model.Product;
import pos.model.User;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CashierView extends JFrame {

    private User loggedInUser;
    private DefaultTableModel cartModel;
    private JLabel totalLabel;
    private List<Product> mockProducts;

    public CashierView(User user) {
        this.loggedInUser = user;

        setTitle("Cashier View - " + user.getFullName());
        setSize(950, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadMockProducts();

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(39, 174, 96));
        topBar.setPreferredSize(new Dimension(950, 50));
        JLabel welcomeLabel = new JLabel("  Cashier: " + user.getFullName());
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

        // Main split: product list LEFT, cart RIGHT
        JSplitPane splitPane = new JSplitPane();
        splitPane.setDividerLocation(420);

        // LEFT — product list
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Products"));

        JTextField searchField = new JTextField();
        searchField.setToolTipText("Search products...");
        leftPanel.add(searchField, BorderLayout.NORTH);

        String[] productCols = {"ID", "Name", "Price", "Stock"};
        DefaultTableModel productModel = new DefaultTableModel(productCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Product p : mockProducts) {
            productModel.addRow(new Object[]{
                p.getId(), p.getName(),
                String.format("KSh %.2f", p.getPrice()),
                p.getQuantityInStock()
            });
        }
        JTable productTable = new JTable(productModel);
        productTable.setRowHeight(28);
        leftPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setBackground(new Color(39, 174, 96));
        addToCartBtn.setForeground(Color.WHITE);
        addToCartBtn.setFocusPainted(false);
        leftPanel.add(addToCartBtn, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);

        // RIGHT — cart
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createTitledBorder("Cart"));

        String[] cartCols = {"Product", "Qty", "Unit Price", "Subtotal"};
        cartModel = new DefaultTableModel(cartCols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(28);
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        totalLabel = new JLabel("Total: KSh 0.00");
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        totalLabel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton checkoutBtn = new JButton("CHECKOUT");
        checkoutBtn.setBackground(new Color(41, 128, 185));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        checkoutBtn.setFocusPainted(false);
        checkoutBtn.setPreferredSize(new Dimension(150, 40));

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(checkoutBtn, BorderLayout.EAST);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // Add to cart logic
        addToCartBtn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a product first.");
                return;
            }
            String name = (String) productModel.getValueAt(selectedRow, 1);
            Product selected = mockProducts.get(selectedRow);
            String qtyStr = JOptionPane.showInputDialog(this, "Quantity for " + name + ":");
            if (qtyStr == null || qtyStr.trim().isEmpty()) return;
            int qty = Integer.parseInt(qtyStr.trim());
            double subtotal = qty * selected.getPrice();
            cartModel.addRow(new Object[]{
                name, qty,
                String.format("KSh %.2f", selected.getPrice()),
                String.format("KSh %.2f", subtotal)
            });
            updateTotal();
        });

        // Checkout logic
        checkoutBtn.addActionListener(e -> {
            if (cartModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Cart is empty.");
                return;
            }
            new ReceiptPrinter(cartModel, totalLabel.getText(), loggedInUser).printReceipt();
            cartModel.setRowCount(0);
            totalLabel.setText("Total: KSh 0.00");
        });
    }

    private void updateTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String sub = cartModel.getValueAt(i, 3).toString().replace("KSh ", "");
            total += Double.parseDouble(sub);
        }
        totalLabel.setText(String.format("Total: KSh %.2f", total));
    }

    private void loadMockProducts() {
        mockProducts = new ArrayList<>();
        mockProducts.add(new Product(1, "Bread", 50.0, 100, null));
        mockProducts.add(new Product(2, "Milk 500ml", 65.0, 80, null));
        mockProducts.add(new Product(3, "Sugar 1kg", 120.0, 60, null));
        mockProducts.add(new Product(4, "Eggs (tray)", 350.0, 40, null));
        mockProducts.add(new Product(5, "Cooking Oil 1L", 220.0, 55, null));
    }
}