import manager.CustomerManager;
import manager.ProductManager;
import manager.SalesManager;
import model.Customer;
import model.Product;
import model.SaleItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Shop Management System - Console Menu
 *
 * Features:
 * - Manage products (add, view, stock, prices)
 * - Manage customers
 * - Make sales and view sales history
 * - See profit and stock value reports
 */
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static ProductManager productManager = new ProductManager();
    private static CustomerManager customerManager = new CustomerManager();
    private static SalesManager salesManager = new SalesManager();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("   SHOP MANAGEMENT SYSTEM");
        System.out.println("====================================");

        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1:
                    productMenu();
                    break;
                case 2:
                    customerMenu();
                    break;
                case 3:
                    salesMenu();
                    break;
                case 4:
                    reportMenu();
                    break;
                case 0:
                    running = false;
                    System.out.println("Thank you! Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }

        scanner.close();
    }

    private static void showMainMenu() {
        System.out.println("\n--------- MAIN MENU ---------");
        System.out.println("1. Products");
        System.out.println("2. Customers");
        System.out.println("3. Sales");
        System.out.println("4. Reports");
        System.out.println("0. Exit");
        System.out.println("-----------------------------");
    }

    // -------------------- PRODUCT MENU --------------------

    private static void productMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------ PRODUCTS ------");
            System.out.println("1. View all products");
            System.out.println("2. Add new product");
            System.out.println("3. Add stock");
            System.out.println("4. Update prices");
            System.out.println("0. Back to main menu");
            System.out.println("---------------------");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    productManager.showAllProducts();
                    break;
                case 2:
                    addProduct();
                    break;
                case 3:
                    addStock();
                    break;
                case 4:
                    updatePrices();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void addProduct() {
        System.out.print("Product name: ");
        String name = scanner.nextLine();
        double cost = readDouble("Cost price: ");
        double sell = readDouble("Sell price: ");
        int stock = readInt("Initial stock: ");

        productManager.addProduct(new Product(name, cost, sell, stock));
    }

    private static void addStock() {
        productManager.showAllProducts();
        int id = readInt("Product ID: ");
        int qty = readInt("Quantity to add: ");
        productManager.addStock(id, qty);
    }

    private static void updatePrices() {
        productManager.showAllProducts();
        int id = readInt("Product ID: ");
        double cost = readDouble("New cost price: ");
        double sell = readDouble("New sell price: ");
        productManager.updatePrices(id, cost, sell);
    }

    // -------------------- CUSTOMER MENU --------------------

    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------ CUSTOMERS ------");
            System.out.println("1. View all customers");
            System.out.println("2. Add new customer");
            System.out.println("0. Back to main menu");
            System.out.println("-----------------------");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    customerManager.showAllCustomers();
                    break;
                case 2:
                    addCustomer();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void addCustomer() {
        System.out.print("Customer name: ");
        String name = scanner.nextLine();
        System.out.print("Phone: ");
        String phone = scanner.nextLine();
        customerManager.addCustomer(new Customer(name, phone));
    }

    // -------------------- SALES MENU --------------------

    private static void salesMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------ SALES ------");
            System.out.println("1. Make a new sale");
            System.out.println("2. View all sales");
            System.out.println("3. View sale details");
            System.out.println("0. Back to main menu");
            System.out.println("-------------------");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    makeSale();
                    break;
                case 2:
                    salesManager.showAllSales();
                    break;
                case 3:
                    int saleId = readInt("Sale ID: ");
                    salesManager.showSaleDetails(saleId);
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void makeSale() {
        customerManager.showAllCustomers();
        int customerId = readInt("Customer ID: ");

        if (customerManager.getCustomerById(customerId) == null) {
            System.out.println("Customer not found.");
            return;
        }

        productManager.showAllProducts();
        List<SaleItem> items = new ArrayList<>();

        System.out.println("Add products to the bill. Enter product ID 0 when done.");
        while (true) {
            int productId = readInt("Product ID (0 to finish): ");
            if (productId == 0) {
                break;
            }
            int qty = readInt("Quantity: ");
            items.add(new SaleItem(productId, null, qty, 0));
        }

        if (items.isEmpty()) {
            System.out.println("No items selected. Sale cancelled.");
            return;
        }

        salesManager.makeSale(customerId, items);
    }

    // -------------------- REPORTS MENU --------------------

    private static void reportMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n------ REPORTS ------");
            System.out.println("1. Profit report");
            System.out.println("2. Stock value");
            System.out.println("0. Back to main menu");
            System.out.println("---------------------");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1:
                    salesManager.showProfitReport();
                    break;
                case 2:
                    salesManager.showStockValue();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // -------------------- HELPERS --------------------

    private static int readInt(String message) {
        System.out.print(message);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        scanner.nextLine(); // clear the leftover newline
        return value;
    }

    private static double readDouble(String message) {
        System.out.print(message);
        while (!scanner.hasNextDouble()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        scanner.nextLine(); // clear the leftover newline
        return value;
    }
}
