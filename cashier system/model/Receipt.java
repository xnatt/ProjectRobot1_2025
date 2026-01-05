package model;

import java.time.LocalDateTime;
import java.util.List;

public class Receipt {
    private String receiptId;
    private LocalDateTime createTime;
    private List<Transaction.TransactionItem> items;
    private double totalAmount;
    private String transactionType;

    // Constructor (keep original logic unchanged)
    public Receipt(String receiptId, List<Transaction.TransactionItem> items, double totalAmount, String transactionType) {
        this.receiptId = receiptId;
        this.createTime = LocalDateTime.now();
        this.items = items;
        this.totalAmount = totalAmount;
        this.transactionType = transactionType;
    }

    // New: Missing 4 getter methods (key fix)
    public String getTransactionType() {
        return transactionType;
    }

    public List<Transaction.TransactionItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    // Original getter methods (reserved)
    public String getReceiptId() {
        return receiptId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    // Original print method (reserved)
    public void printReceipt() {
        System.out.println("===================== Supermarket Receipt =====================");
        System.out.println("Ticket ID：" + receiptId);
        System.out.println("Transaction Type：" + transactionType);
        System.out.println("Transaction Time：" + createTime);
        System.out.println("--------------------------------------------------");
        for (Transaction.TransactionItem item : items) {
            System.out.printf("%-10s %-15s %d units * %.2f yuan = %.2f yuan%n",
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal());
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("Total：%.2f yuan%n", totalAmount);
        System.out.println("==================================================");
    }
}