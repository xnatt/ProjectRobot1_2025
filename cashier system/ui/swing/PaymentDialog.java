package ui.swing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Payment amount input dialog (GUI): replace console input
 */
public class PaymentDialog extends JDialog {
    private JTextField paymentField; // Payment amount input field
    private double paymentAmount = -1; // Store input payment amount (-1 means cancelled)
    private final double totalAmount; // Total amount to be paid

    // Constructor: receive total amount to be paid
    public PaymentDialog(Window owner, double totalAmount) {
        super(owner, "Confirm Payment", ModalityType.APPLICATION_MODAL);
        this.totalAmount = totalAmount;
        initUI();
        setSize(350, 200);
        setLocationRelativeTo(owner); // Center relative to main window
        setResizable(false);
    }

    // Initialize payment dialog UI
    private void initUI() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Prompt text (display total amount to be paid)
        JLabel tipLabel = new JLabel(String.format("Amount to Pay：¥ %.2f", totalAmount));
        tipLabel.setFont(new Font("SimSun", Font.PLAIN, 14));
        panel.add(tipLabel, BorderLayout.NORTH);

        // Payment amount input area
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputPanel.add(new JLabel("Enter Payment Amount："));
        paymentField = new JTextField(10);
        paymentField.setFont(new Font("SimSun", Font.PLAIN, 14));
        paymentField.setToolTipText("Amount must be ≥ " + String.format("%.2f", totalAmount));
        inputPanel.add(paymentField);
        panel.add(inputPanel, BorderLayout.CENTER);

        // Button area (confirm/cancel)
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        JButton confirmBtn = new JButton("Confirm Payment");
        JButton cancelBtn = new JButton("Cancel");

        // Confirm button event
        confirmBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    double input = Double.parseDouble(paymentField.getText().trim());
                    if (input < totalAmount) {
                        AlertUtil.showError("Error", "Insufficient payment amount!");
                        return;
                    }
                    paymentAmount = input; // Record valid payment amount
                    dispose(); // Close dialog
                } catch (NumberFormatException ex) {
                    AlertUtil.showError("Error", "Please enter a valid number!");
                }
            }
        });

        // Cancel button event
        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                paymentAmount = -1; // Mark as cancelled
                dispose();
            }
        });

        btnPanel.add(confirmBtn);
        btnPanel.add(cancelBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        add(panel);
    }

    // Get input payment amount (called externally)
    public double getPaymentAmount() {
        setVisible(true); // Show dialog (block until user operation)
        return paymentAmount;
    }
}