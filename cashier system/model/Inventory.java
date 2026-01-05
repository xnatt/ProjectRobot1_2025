package model;

import java.util.HashMap;
import java.util.Map;

/**
 * Inventory management class (singleton pattern, globally unique inventory)
 */
public class Inventory {
    private static Inventory instance;
    private Map<String, model.Product> productMap;  // Product ID -> Product instance mapping

    // Private constructor (singleton)
    private Inventory() {
        productMap = new HashMap<>();
        // Initialize test data (can be loaded from database in actual projects)
        initTestProducts();
    }

    // Get singleton instance
    public static synchronized Inventory getInstance() {
        if (instance == null) {
            instance = new Inventory();
        }
        return instance;
    }

    // Initialize test products
    private void initTestProducts() {
        productMap.put("P001", new model.Product("P001", "Coca-Cola", 3.5, 100));
        productMap.put("P002", new model.Product("P002", "bread", 5.0, 80));
        productMap.put("P003", new model.Product("P003", "notebook", 12.9, 50));
    }

    // Query product by product ID
    public model.Product getProductById(String productId) {
        return productMap.get(productId);
    }

    // Update product stock (called internally, not exposed to the outside)
    public void updateProductStock(String productId, int quantity, boolean isReturn) throws Exception {
        model.Product product = getProductById(productId);
        if (product == null) throw new Exception("The product does not exist!");
        if (isReturn) {
            product.increaseStock(quantity);  // Return: increase stock
        } else {
            product.decreaseStock(quantity);  // Checkout: reduce stock
        }
    }
}