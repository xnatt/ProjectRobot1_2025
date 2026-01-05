package ui.swing;

import model.Inventory;
import model.Product;
import model.Transaction;
import service.ReturnService;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Return function panel: add return products, input quantity, confirm return, print receipt
 */
public class ReturnPanel extends JPanel {
    private final Inventory inventory = Inventory.getInstance();
    private List<Transaction.TransactionItem> returnItems = new ArrayList<>();

    // UI components
    private JTextField productIdField; // Product ID input field
    private JTextField quantityField;  // Quantity input field
    private JTable itemTable;          // Return list table
    private DefaultTableModel tableModel; // Table data model
    private JLabel totalLabel;         // Refund amount label
    private JButton addBtn;            // Add return product button
    private JButton returnBtn;         // Confirm return button
    private JButton clearBtn;          // Clear button

    public ReturnPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
        initEvent();
    }

    // Initialize UI components
    private void initUI() {
        // 1. Title
        JLabel title = new JLabel("Return Operation");
        title.setFont(new Font("SimSun", Font.BOLD, 20));
        title.setHorizontalAlignment(JLabel.CENTER);
        add(title, BorderLayout.NORTH);

        // 2. Input area
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        inputPanel.add(new JLabel("Product ID："));
        productIdField = new JTextField(15);
        productIdField.setToolTipText("Enter return product ID (e.g. P001)");
        inputPanel.add(productIdField);

        inputPanel.add(new JLabel("Return Quantity："));
        quantityField = new JTextField(10);
        quantityField.setToolTipText("Enter return quantity (positive integer)");
        inputPanel.add(quantityField);

        addBtn = new JButton("Add Return Product");
        clearBtn = new JButton("Clear List");
        inputPanel.add(addBtn);
        inputPanel.add(clearBtn);
        add(inputPanel, BorderLayout.CENTER);

        // 3. Return list table
        String[] tableColumns = {"Product ID", "Product Name", "Unit Price (¥)", "Quantity", "Subtotal (¥)"};
        tableModel = new DefaultTableModel(tableColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemTable = new JTable(tableModel);
        itemTable.setRowHeight(25);
        itemTable.setFont(new Font("SimSun", Font.PLAIN, 14));
        // Center align columns
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tableColumns.length; i++) {
            itemTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        JScrollPane tableScroll = new JScrollPane(itemTable);
        tableScroll.setPreferredSize(new Dimension(700, 300));
        add(tableScroll, BorderLayout.SOUTH);

        // 4. Refund amount and confirmation area
        JPanel totalPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        totalLabel = new JLabel("Refund Amount：¥ 0.00");
        totalLabel.setFont(new Font("SimSun", Font.BOLD, 16));
        totalLabel.setForeground(new Color(39, 174, 96)); // Green
        returnBtn = new JButton("Confirm Return");
        returnBtn.setEnabled(false);
        returnBtn.setFont(new Font("SimSun", Font.PLAIN, 14));
        totalPanel.add(totalLabel);
        totalPanel.add(returnBtn);
        add(totalPanel, BorderLayout.EAST);
    }

    // Initialize button events
    private void initEvent() {
        // 1. Add return product button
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
                    AlertUtil.showError("Error", "Return quantity must be greater than 0!");
                    return;
                }

                // Query product
                Product product = inventory.getProductById(productId);
                if (product == null) {
                    AlertUtil.showError("Error", "Product does not exist, cannot return!");
                    return;
                }

                // Add to return list
                Transaction.TransactionItem item = new Transaction.TransactionItem(
                        product.getProductId(),
                        product.getName(),
                        quantity,
                        product.getPrice()
                );
                returnItems.add(item);
                // Update table
                tableModel.addRow(new Object[]{
                        item.getProductId(),
                        item.getProductName(),
                        String.format("%.2f", item.getUnitPrice()),
                        item.getQuantity(),
                        String.format("%.2f", item.getSubtotal())
                });

                // Update refund amount
                updateTotalAmount();

                // Enable return button
                returnBtn.setEnabled(true);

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
            returnItems.clear();
            tableModel.setRowCount(0);
            updateTotalAmount();
            returnBtn.setEnabled(false);
        });

        // 3. Confirm return button
        returnBtn.addActionListener(e -> {
            try {
                // Execute return business logic
                ReturnService returnService = new ReturnService(returnItems);
                model.Receipt receipt = returnService.execute();

                // Show return receipt dialog
                new ReceiptDialog(receipt, "Return Receipt").setVisible(true);

                // Clear list after successful return
                returnItems.clear();
                tableModel.setRowCount(0);
                updateTotalAmount();
                returnBtn.setEnabled(false);

            } catch (Exception ex) {
                AlertUtil.showError("Return Failed", ex.getMessage());
            }
        });
    }

    // Update refund amount
    private void updateTotalAmount() {
        double total = returnItems.stream().mapToDouble(Transaction.TransactionItem::getSubtotal).sum();
        totalLabel.setText(String.format("Refund Amount：¥ %.2f", total));
    }
}