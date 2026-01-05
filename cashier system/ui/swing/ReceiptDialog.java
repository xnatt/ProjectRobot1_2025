package ui.swing;

import model.Receipt;
import model.Transaction;
import javax.swing.*;
import java.awt.*;

/**
 * Receipt dialog: display transaction details, support simulated printing
 */
public class ReceiptDialog extends JDialog {
    private final Receipt receipt;
    private final String title;

    public ReceiptDialog(Receipt receipt, String title) {
        this.receipt = receipt;
        this.title = title;
        initDialog();
        initContent();
    }

    // Initialize dialog properties
    private void initDialog() {
        setTitle(title);
        setSize(450, 500);
        setModal(true); // Modal window (block main window)
        setLocationRelativeTo(null); // Center display
        setResizable(false);
    }

    // Initialize receipt content
    private void initContent() {
        // Receipt text area (non-editable, monospaced font)
        JTextArea receiptText = new JTextArea();
        receiptText.setEditable(false);
        receiptText.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptText.setText(buildReceiptContent());
        JScrollPane scroll = new JScrollPane(receiptText);
        add(scroll, BorderLayout.CENTER);

        // Print button
        JButton printBtn = new JButton("Print Receipt");
        printBtn.addActionListener(e -> {
            AlertUtil.showInfo("Prompt", "Receipt printed successfully! (Can connect to printer API in actual project)");
            dispose(); // Close dialog
        });
        JPanel btnPanel = new JPanel();
        btnPanel.add(printBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    // Build receipt text content (fixed all errors)
    private String buildReceiptContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("===================== Supermarket Receipt =====================\n");
        sb.append("Receipt ID：").append(receipt.getReceiptId()).append("\n");
        sb.append("Transaction Type：").append(receipt.getTransactionType()).append("\n");
        sb.append("Transaction Time：").append(receipt.getCreateTime()).append("\n");
        sb.append("--------------------------------------------------\n");

        for (Transaction.TransactionItem item : receipt.getItems()) {
            String itemLine = String.format(
                    "%-10s %-15s %d * ¥%.2f = ¥%.2f%n",
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal()
            );
            sb.append(itemLine);
        }

        sb.append("--------------------------------------------------\n");
        sb.append(String.format("Total：¥%.2f%n", receipt.getTotalAmount()));
        sb.append("==================================================\n");
        sb.append("Thank you for your patronage!\n");
        return sb.toString();
    }
}