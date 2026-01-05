package service;

import model.*;
import util.IdGenerator; // Key: Import IdGenerator from util package
import java.util.List;

/**
 * Return business service (inherits Transaction, implements return logic)
 */
public class ReturnService extends Transaction {

    // Constructor (initialize transaction information)
    public ReturnService(List<TransactionItem> items) {
        this.transactionId = IdGenerator.generateTransactionId("RETURN");
        this.items = items;
        calculateTotal(); // Calculate total refund amount during initialization
    }

    // Calculate total refund amount (implement abstract method of parent class)
    @Override
    public void calculateTotal() {
        this.totalAmount = items.stream().mapToDouble(TransactionItem::getSubtotal).sum();
    }

    // Execute return transaction (implement abstract method of parent class)
    @Override
    public Receipt execute() throws Exception {
        Inventory inventory = Inventory.getInstance();

        // 1. Verify if products exist (simplified: can add purchase record verification in actual scenario)
        for (TransactionItem item : items) {
            if (inventory.getProductById(item.getProductId()) == null) {
                throw new Exception("Product " + item.getProductId() + " does not exist, cannot process return!");
            }
        }

        // 2. Update inventory (increase stock of corresponding products)
        for (TransactionItem item : items) {
            inventory.updateProductStock(item.getProductId(), item.getQuantity(), true);
        }

        // 3. Generate return receipt
        this.receipt = new Receipt(IdGenerator.generateReceiptId(), items, totalAmount, "Return");
        System.out.println("\nReturn successful! Generated receipt as follows:");
        receipt.printReceipt();

        System.out.printf("Refund amount: %.2f CNY (returned via original payment method)%n", totalAmount);
        return receipt;
    }
}