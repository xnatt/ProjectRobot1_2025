package ui.swing;

import model.Inventory;
import model.Product;
import model.Transaction;
import service.SaleService;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Cashier function panel: add products, input quantity, payment, print receipt
 */
public class SalePanel extends JPanel {
    private final Inventory inventory = Inventory.getInstance();
    private List<Transaction.TransactionItem> saleItems = new ArrayList<>();

    // UI components
    private JTextField productIdField; // Product ID input field
    private JTextField quantityField;  // Quantity input field
    private JTable itemTable;          // Shopping list table
    private DefaultTableModel tableModel; // Table data model
    private JLabel totalLabel;         // Total amount label
    private JButton addBtn;            // Add product button
    private JButton payBtn;            // Payment button
    private JButton clearBtn;          // Clear button

    public SalePanel() {
        setLayout(new BorderLayout(15, 15)); // Border layout with 15px gaps
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // Inner padding
        initUI();
        initEvent();
    }

    // Initialize UI components
    private void initUI() {
        // 1. Title
        JLabel title = new JLabel("Cashier Operation");
        title.setFont(new Font("SimSun", Font.BOLD, 20));
        title.setHorizontalAlignment(JLabel.CENTER);
        add(title, BorderLayout.NORTH);

        // 2. Input area (Product ID + Quantity + Buttons)
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        inputPanel.add(new JLabel("Product ID："));
        productIdField = new JTextField(15);
        productIdField.setToolTipText("Enter product ID (e.g. P001)");
        inputPanel.add(productIdField);

        inputPanel.add(new JLabel("Purchase Quantity："));
        quantityField = new JTextField(10);
        quantityField.setToolTipText("Enter purchase quantity (positive integer)");
        inputPanel.add(quantityField);

        addBtn = new JButton("Add Product");
        clearBtn = new JButton("Clear List");
        inputPanel.add(addBtn);
        inputPanel.add(clearBtn);
        add(inputPanel, BorderLayout.CENTER);

        // 3. Shopping list table
        String[] tableColumns = {"Product ID", "Product Name", "Unit Price (¥)", "Quantity", "Subtotal (¥)"};
        tableModel = new DefaultTableModel(tableColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table not editable
            }
        };
        itemTable = new JTable(tableModel);
        // Table style optimization
        itemTable.setRowHeight(25);
        itemTable.setFont(new Font("SimSun", Font.PLAIN, 14));
        // Center align columns
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tableColumns.length; i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setPreferredSize(new Dimension(700, 300)); // Table size
        add(tableScroll, BorderLayout.SOUTH);

        // 4. Total and payment area
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        totalLabel = new JLabel("Total Amount：¥ 0.00");
        totalLabel.setFont(new Font("SimSun", Font.BOLD, 16));
        totalLabel.setForeground(Color.RED); // Red for prominence
        payBtn = new JButton("Confirm Payment");
        payBtn.setEnabled(false); // Disabled initially (no products)
        payBtn.setFont(new Font("SimSun", Font.PLAIN, 14));
        totalPanel.add(totalLabel);
        totalPanel.add(payBtn);
        add(totalPanel, BorderLayout.EAST);
    }

    // Initialize button events
    private void initEvent() {
        // 1. Add product button
        addBtn.addActionListener(e -> {
            try {
                String productId = productIdField.getText().trim();
                int quantity = Integer.parseInt(quantityField.getText().trim());

                // Validate input
                if (productId.isEmpty()) {
                    AlertUtil.showError("Error", "Product ID cannot be empty!");
                    return;
                }
                if (quantity <= 0) {
                    AlertUtil.showError("Error", "Purchase quantity must be greater than 0!");
                    return;
                }

                // Query product
                Product product = inventory.getProductById(productId);
                if (product == null) {
                    AlertUtil.showError("Error", "Product does not exist!");
                    return;
                }
                if (product.getStockQuantity() < quantity) {
                    AlertUtil.showError("Error", "Insufficient stock! Current stock：" + product.getStockQuantity());
                    return;
                }

                // Add to shopping list
                Transaction.TransactionItem item = new Transaction.TransactionItem(
                        product.getProductId(),
                        product.getName(),
                        quantity,
                        product.getPrice()
                );
                saleItems.add(item);
                // Update table
                tableModel.addRow(new Object[]{
                        item.getProductId(),
                        item.getProductName(),
                        String.format("%.2f", item.getUnitPrice()),
                        item.getQuantity(),
                        String.format("%.2f", item.getSubtotal())
                });

                // Update total amount
                updateTotalAmount();

                // Enable payment button
                payBtn.setEnabled(true);

                // Clear input fields
                productIdField.setText("");
                quantityField.setText("");

            } catch (NumberFormatException ex) {
                AlertUtil.showError("Error", "Quantity must be an integer!");
            } catch (Exception ex) {
                AlertUtil.showError("Error", ex.getMessage());
            }
        });

        // 2. Clear button
        clearBtn.addActionListener(e -> {
            saleItems.clear();
            tableModel.setRowCount(0); // Clear table
            updateTotalAmount();
            payBtn.setEnabled(false);
        });

        // 3. Payment button (original code)
        payBtn.addActionListener(e -> {
            try {
                // Execute cashier business logic
                SaleService saleService = new SaleService(saleItems);
                model.Receipt receipt = saleService.execute();

                // Show receipt dialog
                new ReceiptDialog(receipt, "Cashier Receipt").setVisible(true);

                // Clear list after successful payment
                saleItems.clear();
                tableModel.setRowCount(0);
                updateTotalAmount();
                payBtn.setEnabled(false);

            } catch (Exception ex) {
                AlertUtil.showError("Payment Failed", ex.getMessage());
            }
        });

        // Payment button event handling in SalePanel.java (modified code)
        payBtn.addActionListener(e -> {
            try {
                // Execute cashier business logic
                SaleService saleService = new SaleService(saleItems);
                // Key modification: pass top-level window of current panel to payment service
                Window owner = SwingUtilities.getWindowAncestor(SalePanel.this);
                saleService.execute(owner); // New overloaded method that receives window object

                // Show receipt dialog
                new ReceiptDialog(saleService.getReceipt(), "Cashier Receipt").setVisible(true);

                // Clear list after successful payment
                saleItems.clear();
                tableModel.setRowCount(0);
                updateTotalAmount();
                payBtn.setEnabled(false);

            } catch (Exception ex) {
                AlertUtil.showError("Payment Failed", ex.getMessage());
            }
        });
    }

    // Update total amount
    private void updateTotalAmount() {
        double total = saleItems.stream().mapToDouble(Transaction.TransactionItem::getSubtotal).sum();
        totalLabel.setText(String.format("Total Amount：¥ %.2f", total));
    }
}