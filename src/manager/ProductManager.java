package manager;

import db.Database;
import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all product-related database work:
 * add, view, update stock, update prices.
 */
public class ProductManager {

    /** Add a new product to the shop */
    public void addProduct(Product product) {
        String sql = "INSERT INTO products (name, cost_price, sell_price, stock) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getCostPrice());
            stmt.setDouble(3, product.getSellPrice());
            stmt.setInt(4, product.getStock());
            stmt.executeUpdate();
            System.out.println("Product added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
    }

    /** Get all products */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Product p = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("cost_price"),
                        rs.getDouble("sell_price"),
                        rs.getInt("stock")
                );
                products.add(p);
            }

        } catch (SQLException e) {
            System.out.println("Error reading products: " + e.getMessage());
        }

        return products;
    }

    /** Find one product by id */
    public Product getProductById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("cost_price"),
                        rs.getDouble("sell_price"),
                        rs.getInt("stock")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error finding product: " + e.getMessage());
        }

        return null;
    }

    /** Add more stock to an existing product */
    public void addStock(int productId, int quantity) {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Stock updated successfully!");
            } else {
                System.out.println("Product not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating stock: " + e.getMessage());
        }
    }

    /** Update cost and sell price of a product */
    public void updatePrices(int productId, double costPrice, double sellPrice) {
        String sql = "UPDATE products SET cost_price = ?, sell_price = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, costPrice);
            stmt.setDouble(2, sellPrice);
            stmt.setInt(3, productId);
            int rows = stmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Prices updated successfully!");
            } else {
                System.out.println("Product not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating prices: " + e.getMessage());
        }
    }

    /** Reduce stock when a sale happens */
    public void reduceStock(int productId, int quantity) {
        String sql = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantity);
            stmt.setInt(2, productId);
            stmt.setInt(3, quantity);
            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error reducing stock: " + e.getMessage());
        }
    }

    /** Show all products on screen */
    public void showAllProducts() {
        List<Product> products = getAllProducts();

        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.println("\n========== PRODUCTS IN STOCK ==========");
        for (Product p : products) {
            System.out.println(p);
        }
        System.out.println("=======================================\n");
    }
}
