-- Simple Shop Management Database
-- Run this in MySQL before starting the Java app

CREATE DATABASE IF NOT EXISTS shop_db;
USE shop_db;

-- Products in the shop
CREATE TABLE IF NOT EXISTS products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    cost_price DOUBLE NOT NULL,   -- what we pay to buy/stock the product
    sell_price DOUBLE NOT NULL,   -- what customer pays
    stock INT NOT NULL DEFAULT 0
);

-- Customers who buy from the shop
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20)
);

-- Sales (one sale = one purchase by a customer)
CREATE TABLE IF NOT EXISTS sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    sale_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DOUBLE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Items sold in each sale
CREATE TABLE IF NOT EXISTS sale_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    price_at_sale DOUBLE NOT NULL,  -- sell price at the time of sale
    FOREIGN KEY (sale_id) REFERENCES sales(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Some sample data to get started
INSERT INTO products (name, cost_price, sell_price, stock) VALUES
('Notebook', 20.00, 35.00, 50),
('Pen', 5.00, 10.00, 100),
('Pencil Box', 40.00, 65.00, 30),
('Water Bottle', 80.00, 120.00, 25),
('Backpack', 300.00, 450.00, 15);

INSERT INTO customers (name, phone) VALUES
('Rahul Sharma', '9876543210'),
('Priya Patel', '9123456780'),
('Amit Kumar', '9988776655');
