package service;

import ui.swing.AlertUtil;
import ui.swing.PaymentDialog;
import javax.swing.*;
import java.awt.*;

/**
 * Payment verification service (adapts to GUI)
 */
public class PaymentService {
    // Verify payment: receive main window object (for dialog centering) and total amount
    public double validatePayment(Window owner, double totalAmount) throws Exception {
        // Call payment dialog to get amount entered by user
        PaymentDialog paymentDialog = new PaymentDialog(owner, totalAmount);
        double payment = paymentDialog.getPaymentAmount();

        // Handle payment cancellation
        if (payment == -1) {
            throw new Exception("User cancelled payment");
        }

        // Calculate change and prompt (GUI dialog)
        double change = payment - totalAmount;
        if (change > 0) {
            AlertUtil.showInfo("Payment Successful", String.format("Payment Amount: ¥ %.2f\nChange: ¥ %.2f", payment, change));
        } else {
            AlertUtil.showInfo("Payment Successful", String.format("Payment Amount: ¥ %.2f (Exact amount paid)", payment));
        }

        return payment;
    }

    // Overloaded method for backward compatibility (optional to retain)
    public double validatePayment(double totalAmount) throws Exception {
        return validatePayment(JOptionPane.getRootFrame(), totalAmount);
    }
}