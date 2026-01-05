package ui.swing;

import javax.swing.*;

/**
 * Swing pop-up prompt utility class: error prompt, information prompt
 */
public class AlertUtil {
    // Error prompt (red icon)
    public static void showError(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    // Information prompt (blue icon)
    public static void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(
                null,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}