package model;

/**
 * Product entity class (corresponds to the core entity in the domain model)
 */
public class Product {
    private String productId;   // Product ID (unique identifier)
    private String name;        // Product name
    private double price;       // Unit price
    private int stockQuantity;  // Stock quantity

    // Constructor
    public Product(String productId, String name, double price, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    // Getter/Setter
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }

    // Reduce stock (called during checkout)
    public void decreaseStock(int quantity) throws Exception {
        if (quantity <= 0) throw new Exception("The purchase quantity cannot be negative!");
        if (this.stockQuantity < quantity) throw new Exception("Insufficient inventory!");
        this.stockQuantity -= quantity;
    }

    // Increase stock (called during return)
    public void increaseStock(int quantity) throws Exception {
        if (quantity <= 0) throw new Exception("The return quantity cannot be negative!");
        this.stockQuantity += quantity;
    }
}