package ui.swing;

import javax.swing.*;
import java.awt.*;

/**
 * Swing main window: tab switching (cashier/return) + exit button
 */
public class POSMainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout); // Card layout (switch panels)
    private ui.swing.SalePanel salePanel;
    private ui.swing.ReturnPanel returnPanel;

    public POSMainFrame() {
        initFrame();
        initPanels();
        initMenuBar();
    }

    // Initialize basic window properties
    private void initFrame() {
        setTitle("Supermarket POS System - Cashier/Return Management");
        setSize(800, 600); // Window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Exit program when window closed
        setLocationRelativeTo(null); // Center display
        setResizable(false); // Disable resizing
    }

    // Initialize function panels (cashier/return)
    private void initPanels() {
        salePanel = new ui.swing.SalePanel();
        returnPanel = new ui.swing.ReturnPanel();
        contentPanel.add(salePanel, "SALE");
        contentPanel.add(returnPanel, "RETURN");
        add(contentPanel, BorderLayout.CENTER); // Place function panels in center
    }

    // Initialize menu bar (switch panels + exit)
    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Function menu (switch cashier/return)
        JMenu functionMenu = new JMenu("Functions");
        JMenuItem saleItem = new JMenuItem("Cashier Operation");
        JMenuItem returnItem = new JMenuItem("Return Operation");
        saleItem.addActionListener(e -> cardLayout.show(contentPanel, "SALE"));
        returnItem.addActionListener(e -> cardLayout.show(contentPanel, "RETURN"));
        functionMenu.add(saleItem);
        functionMenu.add(returnItem);

        // Exit menu
        JMenu exitMenu = new JMenu("System");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        exitMenu.add(exitItem);

        menuBar.add(functionMenu);
        menuBar.add(Box.createHorizontalGlue()); // Align exit menu to right
        menuBar.add(exitMenu);
        setJMenuBar(menuBar);
    }

    // Launch main window
    public static void main(String[] args) {
        // Swing must run in EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            POSMainFrame frame = new POSMainFrame();
            frame.setVisible(true);
        });
    }
}