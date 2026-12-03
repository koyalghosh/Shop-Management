package model;

/**
 * Represents one product in the shop.
 */
public class Product {
    private int id;
    private String name;
    private double costPrice;   // money we spend to get this product
    private double sellPrice;   // money customer pays
    private int stock;          // how many we have in the shop

    public Product() {
    }

    public Product(int id, String name, double costPrice, double sellPrice, int stock) {
        this.id = id;
        this.name = name;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.stock = stock;
    }

    public Product(String name, double costPrice, double sellPrice, int stock) {
        this.name = name;
        this.costPrice = costPrice;
        this.sellPrice = sellPrice;
        this.stock = stock;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }

    public double getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(double sellPrice) {
        this.sellPrice = sellPrice;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    /** Profit we make on selling one unit */
    public double getProfitPerUnit() {
        return sellPrice - costPrice;
    }

    @Override
    public String toString() {
        return "ID: " + id
                + " | " + name
                + " | Cost: " + costPrice
                + " | Sell: " + sellPrice
                + " | Stock: " + stock
                + " | Profit/unit: " + getProfitPerUnit();
    }
}
