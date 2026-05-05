package pos.db;

import pos.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // ── GET ALL PRODUCTS ─────────────────────────────────────
    // Called by ProductsPanel and CashierView to fill their tables
    public static List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT id, name, price, quantity_in_stock, image_path " +
                     "FROM products ORDER BY name ASC";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity_in_stock"),
                    rs.getString("image_path")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Get products error: " + e.getMessage());
        }
        return list;
    }

    // ── ADD PRODUCT ──────────────────────────────────────────
    // Called by ProductsPanel when manager clicks Save in Add dialog
    public static boolean addProduct(String name, double price,
                                     int quantity, String imagePath) {
        String sql = "INSERT INTO products (name, price, quantity_in_stock, image_path) " +
                     "VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, price);
            stmt.setInt(3, quantity);
            stmt.setString(4, imagePath);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Add product error: " + e.getMessage());
            return false;
        }
    }

    // ── UPDATE STOCK ─────────────────────────────────────────
    // Called by ProductsPanel when manager clicks Update Stock
    public static boolean updateStock(int productId, int newQuantity) {
        String sql = "UPDATE products SET quantity_in_stock = ? WHERE id = ?";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Update stock error: " + e.getMessage());
            return false;
        }
    }

    // ── DELETE PRODUCT ───────────────────────────────────────
    // Called by ProductsPanel when manager clicks Delete
    public static boolean deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            stmt.setInt(1, productId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Delete product error: " + e.getMessage());
            return false;
        }
    }

    // ── REDUCE STOCK AFTER SALE ──────────────────────────────
    // Called automatically by SalesDAO.processSale()
    // every time a product is sold, its stock goes down
    public static boolean reduceStock(int productId, int quantitySold) {
        String sql = "UPDATE products " +
                     "SET quantity_in_stock = quantity_in_stock - ? " +
                     "WHERE id = ?";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            stmt.setInt(1, quantitySold);
            stmt.setInt(2, productId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Reduce stock error: " + e.getMessage());
            return false;
        }
    }
}