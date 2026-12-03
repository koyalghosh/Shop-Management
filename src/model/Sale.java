package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one sale (one bill) when a customer buys products.
 */
public class Sale {
    private int id;
    private int customerId;
    private String customerName;
    private String saleDate;
    private double totalAmount;
    private List<SaleItem> items;

    public Sale() {
        this.items = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(String saleDate) {
        this.saleDate = saleDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    public void addItem(SaleItem item) {
        this.items.add(item);
    }

    @Override
    public String toString() {
        return "Sale #" + id
                + " | Customer: " + customerName
                + " | Date: " + saleDate
                + " | Total: " + totalAmount;
    }
}
