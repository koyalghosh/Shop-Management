# Shop Management System (Java + MySQL)

A small, easy-to-understand Java console app for a shop.

## What it does

* Manage products (name, cost price, sell price, stock)
* Manage customers
* Make sales (customer buys products)
* Reduce stock automatically when something is sold
* View sales history
* See profit report and stock value

## Project structure

```
shop-management/
  database/
    shop_db.sql          <- MySQL tables + sample data
  lib/                   <- put MySQL JDBC jar here
  src/
    Main.java            <- console menu
    db/
      Database.java      <- MySQL connection settings
    model/
      Product.java
      Customer.java
      Sale.java
      SaleItem.java
    manager/
      ProductManager.java
      CustomerManager.java
      SalesManager.java
  README.md
```

## Requirements

* Java JDK 8 or higher
* MySQL Server
* MySQL Connector/J (JDBC driver)

## Setup steps

### 1. Create the database

Open MySQL (Workbench or terminal) and run the SQL file:

```
database/shop_db.sql
```

Or from terminal:

```bash
mysql -u root -p < database/shop_db.sql
```

### 2. Set your MySQL password

Open `src/db/Database.java` and change these if needed:

```java
private static final String URL = "jdbc:mysql://localhost:3306/shop_db";
private static final String USER = "root";
private static final String PASSWORD = "root";  // your MySQL password
```

### 3. Download the MySQL JDBC driver

1. Download MySQL Connector/J from:
   https://dev.mysql.com/downloads/connector/j/
2. Put the `.jar` file inside the `lib/` folder
   Example name: `mysql-connector-j-8.x.x.jar`

### 4. Compile

From the `shop-management` folder:

```bash
javac -cp "lib/*" -d out src/Main.java src/db/*.java src/model/*.java src/manager/*.java
```

On Windows (Command Prompt):

```bash
javac -cp "lib/*" -d out src\Main.java src\db\*.java src\model\*.java src\manager\*.java
```

### 5. Run

Mac / Linux:

```bash
java -cp "out:lib/*" Main
```

Windows:

```bash
java -cp "out;lib/*" Main
```

## How to use (menu)

1. **Products** – view, add products, add stock, update prices
2. **Customers** – view / add customers
3. **Sales** – make a sale, view sales, view one sale in detail
4. **Reports** – profit report, stock value

Sample products and customers are already inserted by the SQL file, so you can start making a sale right away.

## Notes

* This project uses plain Java + JDBC only (no Spring, no Hibernate).
* Code is kept simple on purpose so it is easy to read and learn.
