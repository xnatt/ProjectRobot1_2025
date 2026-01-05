package service;

import model.Inventory;
import model.Receipt;
import model.Transaction;
import ui.swing.AlertUtil;
import util.IdGenerator;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SaleService extends Transaction {
    private PaymentService paymentService;
    private Receipt receipt; // Store the generated receipt (for external access)

    public SaleService(List<Transaction.TransactionItem> items) {
        this.transactionId = IdGenerator.generateTransactionId("SALE");
        this.items = items;
        this.paymentService = new PaymentService();
        calculateTotal();
    }

    // New: Execution method that receives window object (adapts to GUI payment)
    public Receipt execute(Window owner) throws Exception {
        Inventory inventory = Inventory.getInstance();

        // Call payment service (pass window object to pop up GUI payment dialog)
        double payment = paymentService.validatePayment(owner, totalAmount);

        // Update inventory (reduce stock of corresponding products)
        for (Transaction.TransactionItem item : items) {
            inventory.updateProductStock(item.getProductId(), item.getQuantity(), false);
        }

        // Generate receipt
        this.receipt = new Receipt(IdGenerator.generateReceiptId(), items, totalAmount, "Cashier");
        System.out.println("\nCheckout successful! Generated receipt as follows:");
        receipt.printReceipt();

        return receipt;
    }

    // Original execute method (retained for console compatibility)
    @Override
    public Receipt execute() throws Exception {
        return execute(JOptionPane.getRootFrame());
    }

    // New: Getter method for receipt
    public Receipt getReceipt() {
        return receipt;
    }

    @Override
    public void calculateTotal() {
        this.totalAmount = items.stream().mapToDouble(Transaction.TransactionItem::getSubtotal).sum();
    }
}