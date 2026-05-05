package pos.db;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class SalesDAO {

    // ── PROCESS SALE ─────────────────────────────────────────
    // Called by CashierView when the cashier clicks CHECKOUT
    // cartItems format: each row is {productId, productName, quantity, subtotal}
    // This method:
    //   1. Inserts one row into sales table
    //   2. Inserts one row per item into sale_items table
    //   3. Reduces stock in products table for each item
    public static boolean processSale(Object[][] cartItems,
                                      int cashierId,
                                      double totalAmount) {
        Connection conn = DatabaseConnection.getConnection();
        try {
            // Turn off auto-commit so all inserts succeed or all fail together
            conn.setAutoCommit(false);

            // Step 1 — insert into sales table
            String saleSql = "INSERT INTO sales (cashier_id, total_amount) " +
                             "VALUES (?, ?)";
            PreparedStatement saleStmt = conn.prepareStatement(
                saleSql, Statement.RETURN_GENERATED_KEYS);
            saleStmt.setInt(1, cashierId);
            saleStmt.setDouble(2, totalAmount);
            saleStmt.executeUpdate();

            // Get the auto-generated sale ID
            ResultSet keys = saleStmt.getGeneratedKeys();
            int saleId = 0;
            if (keys.next()) {
                saleId = keys.getInt(1);
            }

            // Step 2 — insert each cart item into sale_items
            String itemSql = "INSERT INTO sale_items " +
                             "(sale_id, product_id, quantity, subtotal) " +
                             "VALUES (?, ?, ?, ?)";
            PreparedStatement itemStmt = conn.prepareStatement(itemSql);

            for (Object[] item : cartItems) {
                int productId  = (int)    item[0];
                int quantity   = (int)    item[2];
                double subtotal = (double) item[3];

                itemStmt.setInt(1, saleId);
                itemStmt.setInt(2, productId);
                itemStmt.setInt(3, quantity);
                itemStmt.setDouble(4, subtotal);
                itemStmt.addBatch();

                // Step 3 — reduce stock for this product
                ProductDAO.reduceStock(productId, quantity);
            }

            itemStmt.executeBatch();

            // All good — commit everything
            conn.commit();
            conn.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            System.out.println("Process sale error: " + e.getMessage());
            try {
                // Something went wrong — undo everything
                conn.rollback();
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Rollback error: " + ex.getMessage());
            }
            return false;
        }
    }

    // ── GET WEEKLY SALES ─────────────────────────────────────
    // Called by SalesGraphPanel for "This Week" chart
    // Returns a map of day name -> total amount
    // e.g. {"Monday" -> 3200.0, "Tuesday" -> 4750.0}
    public static Map<String, Double> getWeeklySales() {
        Map<String, Double> data = new LinkedHashMap<>();
        String sql = "SELECT DAYNAME(sale_date) AS day, " +
                     "SUM(total_amount) AS total " +
                     "FROM sales " +
                     "WHERE sale_date >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                     "GROUP BY DAYNAME(sale_date), DATE(sale_date) " +
                     "ORDER BY DATE(sale_date) ASC";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("day"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.out.println("Weekly sales error: " + e.getMessage());
        }
        return data;
    }

    // ── GET MONTHLY SALES ────────────────────────────────────
    // Called by SalesGraphPanel for "This Month" chart
    // Returns a map of week label -> total amount
    // e.g. {"Week 1" -> 18500.0, "Week 2" -> 21300.0}
    public static Map<String, Double> getMonthlySales() {
        Map<String, Double> data = new LinkedHashMap<>();
        String sql = "SELECT CONCAT('Week ', CEIL(DAY(sale_date) / 7)) AS week, " +
                     "SUM(total_amount) AS total " +
                     "FROM sales " +
                     "WHERE MONTH(sale_date) = MONTH(NOW()) " +
                     "AND YEAR(sale_date) = YEAR(NOW()) " +
                     "GROUP BY week " +
                     "ORDER BY week ASC";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("week"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.out.println("Monthly sales error: " + e.getMessage());
        }
        return data;
    }

    // ── GET SIX MONTH SALES ──────────────────────────────────
    // Called by SalesGraphPanel for "Last 6 Months" chart
    // Returns a map of month name -> total amount
    // e.g. {"January" -> 74500.0, "February" -> 91200.0}
    public static Map<String, Double> getSixMonthSales() {
        Map<String, Double> data = new LinkedHashMap<>();
        String sql = "SELECT MONTHNAME(sale_date) AS month, " +
                     "SUM(total_amount) AS total " +
                     "FROM sales " +
                     "WHERE sale_date >= DATE_SUB(NOW(), INTERVAL 6 MONTH) " +
                     "GROUP BY MONTHNAME(sale_date), MONTH(sale_date) " +
                     "ORDER BY MONTH(sale_date) ASC";
        try {
            PreparedStatement stmt = DatabaseConnection.getConnection()
                                         .prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("month"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.out.println("Six month sales error: " + e.getMessage());
        }
        return data;
    }
}