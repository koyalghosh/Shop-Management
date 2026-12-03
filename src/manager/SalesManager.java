package manager;

import db.Database;
import model.Product;
import model.Sale;
import model.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles sales: making a sale, viewing sales history, and simple profit reports.
 */
public class SalesManager {

    private ProductManager productManager = new ProductManager();

    /**
     * Make a sale for a customer.
     * items = list of SaleItem (product + quantity)
     */
    public void makeSale(int customerId, List<SaleItem> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("No items to sell.");
            return;
        }

        // Check stock first
        for (SaleItem item : items) {
            Product product = productManager.getProductById(item.getProductId());
            if (product == null) {
                System.out.println("Product ID " + item.getProductId() + " not found. Sale cancelled.");
                return;
            }
            if (product.getStock() < item.getQuantity()) {
                System.out.println("Not enough stock for " + product.getName()
                        + ". Available: " + product.getStock()
                        + ", Requested: " + item.getQuantity());
                System.out.println("Sale cancelled.");
                return;
            }
            // fill in name and price from current product data
            item.setProductName(product.getName());
            item.setPriceAtSale(product.getSellPrice());
        }

        // Calculate total
        double total = 0;
        for (SaleItem item : items) {
            total += item.getLineTotal();
        }

        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);  // start a simple transaction

            // 1) Insert into sales table
            String saleSql = "INSERT INTO sales (customer_id, total_amount) VALUES (?, ?)";
            PreparedStatement saleStmt = conn.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS);
            saleStmt.setInt(1, customerId);
            saleStmt.setDouble(2, total);
            saleStmt.executeUpdate();

            ResultSet keys = saleStmt.getGeneratedKeys();
            int saleId = 0;
            if (keys.next()) {
                saleId = keys.getInt(1);
            }
            saleStmt.close();

            // 2) Insert each sale item and reduce stock
            String itemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, price_at_sale) VALUES (?, ?, ?, ?)";
            String stockSql = "UPDATE products SET stock = stock - ? WHERE id = ?";

            PreparedStatement itemStmt = conn.prepareStatement(itemSql);
            PreparedStatement stockStmt = conn.prepareStatement(stockSql);

            for (SaleItem item : items) {
                itemStmt.setInt(1, saleId);
                itemStmt.setInt(2, item.getProductId());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPriceAtSale());
                itemStmt.executeUpdate();

                stockStmt.setInt(1, item.getQuantity());
                stockStmt.setInt(2, item.getProductId());
                stockStmt.executeUpdate();
            }

            itemStmt.close();
            stockStmt.close();
            conn.commit();

            System.out.println("\n========== SALE COMPLETE ==========");
            System.out.println("Sale ID: " + saleId);
            System.out.println("Total Amount: " + total);
            for (SaleItem item : items) {
                System.out.println(item);
            }
            System.out.println("===================================\n");

        } catch (SQLException e) {
            System.out.println("Error making sale: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    /** Show all sales */
    public void showAllSales() {
        String sql = "SELECT s.id, s.sale_date, s.total_amount, c.name AS customer_name "
                + "FROM sales s JOIN customers c ON s.customer_id = c.id "
                + "ORDER BY s.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n========== ALL SALES ==========");
            boolean found = false;

            while (rs.next()) {
                found = true;
                Sale sale = new Sale();
                sale.setId(rs.getInt("id"));
                sale.setSaleDate(rs.getString("sale_date"));
                sale.setTotalAmount(rs.getDouble("total_amount"));
                sale.setCustomerName(rs.getString("customer_name"));
                System.out.println(sale);
            }

            if (!found) {
                System.out.println("No sales yet.");
            }
            System.out.println("===============================\n");

        } catch (SQLException e) {
            System.out.println("Error reading sales: " + e.getMessage());
        }
    }

    /** Show details of one sale including items */
    public void showSaleDetails(int saleId) {
        String saleSql = "SELECT s.id, s.sale_date, s.total_amount, c.name AS customer_name "
                + "FROM sales s JOIN customers c ON s.customer_id = c.id "
                + "WHERE s.id = ?";

        String itemsSql = "SELECT si.quantity, si.price_at_sale, p.name AS product_name "
                + "FROM sale_items si JOIN products p ON si.product_id = p.id "
                + "WHERE si.sale_id = ?";

        try (Connection conn = Database.getConnection()) {

            PreparedStatement saleStmt = conn.prepareStatement(saleSql);
            saleStmt.setInt(1, saleId);
            ResultSet saleRs = saleStmt.executeQuery();

            if (!saleRs.next()) {
                System.out.println("Sale not found.");
                saleStmt.close();
                return;
            }

            System.out.println("\n========== SALE DETAILS ==========");
            System.out.println("Sale #" + saleRs.getInt("id")
                    + " | Customer: " + saleRs.getString("customer_name")
                    + " | Date: " + saleRs.getString("sale_date")
                    + " | Total: " + saleRs.getDouble("total_amount"));
            saleStmt.close();

            PreparedStatement itemsStmt = conn.prepareStatement(itemsSql);
            itemsStmt.setInt(1, saleId);
            ResultSet itemsRs = itemsStmt.executeQuery();

            System.out.println("Items:");
            while (itemsRs.next()) {
                String name = itemsRs.getString("product_name");
                int qty = itemsRs.getInt("quantity");
                double price = itemsRs.getDouble("price_at_sale");
                System.out.println("  - " + name + " x " + qty + " @ " + price + " = " + (qty * price));
            }
            itemsStmt.close();
            System.out.println("==================================\n");

        } catch (SQLException e) {
            System.out.println("Error reading sale details: " + e.getMessage());
        }
    }

    /**
     * Simple report: total sales money, total cost of goods sold, and profit.
     */
    public void showProfitReport() {
        String sql = "SELECT "
                + "SUM(si.quantity * si.price_at_sale) AS total_sales, "
                + "SUM(si.quantity * p.cost_price) AS total_cost "
                + "FROM sale_items si "
                + "JOIN products p ON si.product_id = p.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n========== PROFIT REPORT ==========");
            if (rs.next()) {
                double totalSales = rs.getDouble("total_sales");
                double totalCost = rs.getDouble("total_cost");
                double profit = totalSales - totalCost;

                System.out.println("Total Sales Revenue : " + totalSales);
                System.out.println("Total Cost of Goods : " + totalCost);
                System.out.println("Total Profit        : " + profit);
            } else {
                System.out.println("No sales data yet.");
            }
            System.out.println("===================================\n");

        } catch (SQLException e) {
            System.out.println("Error creating report: " + e.getMessage());
        }
    }

    /** Show current stock value (based on cost price) */
    public void showStockValue() {
        List<Product> products = productManager.getAllProducts();

        double totalCostValue = 0;
        double totalSellValue = 0;

        System.out.println("\n========== STOCK VALUE ==========");
        for (Product p : products) {
            double costValue = p.getCostPrice() * p.getStock();
            double sellValue = p.getSellPrice() * p.getStock();
            totalCostValue += costValue;
            totalSellValue += sellValue;
            System.out.println(p.getName()
                    + " | Qty: " + p.getStock()
                    + " | Cost value: " + costValue
                    + " | Sell value: " + sellValue);
        }
        System.out.println("---------------------------------");
        System.out.println("Total stock cost value : " + totalCostValue);
        System.out.println("Total stock sell value : " + totalSellValue);
        System.out.println("=================================\n");
    }
}
