package model;

import java.util.List;

/**
 * Abstract transaction class (parent class of checkout/return)
 */
public abstract class Transaction {
    protected String transactionId;    // Transaction ID
    protected List<TransactionItem> items; // Transaction product list
    protected double totalAmount;      // Total amount
    protected model.Receipt receipt;         // Associated receipt

    // Calculate total amount (abstract method, implemented by subclasses)
    public abstract void calculateTotal();

    // Execute transaction (abstract method, subclass implementation: checkout/return logic)
    public abstract model.Receipt execute() throws Exception;

    // Inner class: Transaction item (records product ID, name, quantity, unit price, subtotal)
    public static class TransactionItem {
        private String productId;
        private String productName;
        private int quantity;
        private double unitPrice;
        private double subtotal;

        public TransactionItem(String productId, String productName, int quantity, double unitPrice) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = quantity * unitPrice; // Calculate subtotal
        }

        // Getter
        public String getProductId() { return productId; }
        public String getProductName() { return productName; }
        public int getQuantity() { return quantity; }
        public double getUnitPrice() { return unitPrice; }
        public double getSubtotal() { return subtotal; }
    }
}