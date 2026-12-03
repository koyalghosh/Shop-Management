package manager;

import db.Database;
import model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles customer-related database work.
 */
public class CustomerManager {

    /** Add a new customer */
    public void addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (name, phone) VALUES (?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getPhone());
            stmt.executeUpdate();
            System.out.println("Customer added successfully!");

        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        }
    }

    /** Get all customers */
    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error reading customers: " + e.getMessage());
        }

        return customers;
    }

    /** Find one customer by id */
    public Customer getCustomerById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")
                );
            }

        } catch (SQLException e) {
            System.out.println("Error finding customer: " + e.getMessage());
        }

        return null;
    }

    /** Show all customers on screen */
    public void showAllCustomers() {
        List<Customer> customers = getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.println("\n========== CUSTOMERS ==========");
        for (Customer c : customers) {
            System.out.println(c);
        }
        System.out.println("===============================\n");
    }
}
