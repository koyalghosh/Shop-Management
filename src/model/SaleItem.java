package model;

/**
 * One line on a sale bill: which product and how many were bought.
 */
public class SaleItem {
    private int id;
    private int saleId;
    private int productId;
    private String productName;
    private int quantity;
    private double priceAtSale;

    public SaleItem() {
    }

    public SaleItem(int productId, String productName, int quantity, double priceAtSale) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.priceAtSale = priceAtSale;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPriceAtSale() {
        return priceAtSale;
    }

    public void setPriceAtSale(double priceAtSale) {
        this.priceAtSale = priceAtSale;
    }

    public double getLineTotal() {
        return quantity * priceAtSale;
    }

    @Override
    public String toString() {
        return "  - " + productName
                + " x " + quantity
                + " @ " + priceAtSale
                + " = " + getLineTotal();
    }
}
