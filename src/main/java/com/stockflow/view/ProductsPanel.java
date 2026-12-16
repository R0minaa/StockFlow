package com.stockflow.view;

import com.stockflow.dao.ProductDAO;
import com.stockflow.model.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ProductsPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final List<Product> cachedProducts = new ArrayList<>();
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> stockFilter;
    private JLabel statusLabel;
    private JLabel totalValue;
    private JLabel lowStockValue;
    private JLabel shownValue;

    public ProductsPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(ViewStyles.BACKGROUND);
        setBorder(new EmptyBorder(22, 26, 24, 26));

        JButton addButton = new JButton("+  Add product");
        ViewStyles.styleButton(addButton, ViewStyles.Tone.PRIMARY);
        addButton.addActionListener(e -> addProduct());
        add(ViewStyles.pageHeader("Product catalogue", "Search and manage the items in your inventory.", addButton),
                BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 13));
        content.setOpaque(false);
        content.add(createSummaryCards(), BorderLayout.NORTH);
        content.add(createProductTable(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setForeground(ViewStyles.MUTED);
        add(statusLabel, BorderLayout.SOUTH);
        refreshData();
    }

    private JPanel createSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(900, 77));
        totalValue = new JLabel("—");
        lowStockValue = new JLabel("—");
        shownValue = new JLabel("—");
        cards.add(summaryCard("TOTAL PRODUCTS", totalValue, new Color(53, 125, 230)));
        cards.add(summaryCard("LOW STOCK", lowStockValue, new Color(232, 151, 51)));
        cards.add(summaryCard("CURRENT VIEW", shownValue, new Color(28, 160, 112)));
        return cards;
    }

    private JPanel summaryCard(String title, JLabel value, Color accent) {
        JPanel card = ViewStyles.card();
        card.setLayout(new BorderLayout(8, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ViewStyles.BORDER),
                        new EmptyBorder(10, 13, 10, 13))));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 10));
        heading.setForeground(ViewStyles.MUTED);
        value.setFont(new Font("Arial", Font.BOLD, 20));
        value.setForeground(ViewStyles.INK);
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel createProductTable() {
        JPanel panel = ViewStyles.card();
        panel.setLayout(new BorderLayout(0, 12));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        JLabel searchIcon = new JLabel("Search");
        searchIcon.setForeground(ViewStyles.MUTED);
        searchField = new JTextField(17);
        ViewStyles.styleField(searchField);
        stockFilter = new JComboBox<>(new String[]{"All products", "Low stock", "Out of stock"});
        ViewStyles.styleCombo(stockFilter);
        filters.add(searchIcon);
        filters.add(searchField);
        filters.add(stockFilter);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        ViewStyles.styleButton(editButton, ViewStyles.Tone.SECONDARY);
        ViewStyles.styleButton(deleteButton, ViewStyles.Tone.DANGER);
        editButton.addActionListener(e -> editProduct());
        deleteButton.addActionListener(e -> deleteProduct());
        actions.add(editButton);
        actions.add(deleteButton);
        toolbar.add(filters, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Product", "SKU", "Category", "Supplier", "On hand", "Minimum", "Cost", "Price"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        ViewStyles.styleTable(productTable);
        productTable.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!selected) {
                    int quantity = (int) tableModel.getValueAt(row, 5);
                    int minimum = (int) tableModel.getValueAt(row, 6);
                    cell.setForeground(quantity == 0 ? ViewStyles.RED
                            : quantity <= minimum ? new Color(190, 125, 28) : ViewStyles.GREEN);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return cell;
            }
        });

        JScrollPane scroll = new JScrollPane(productTable);
        scroll.setBorder(BorderFactory.createLineBorder(ViewStyles.BORDER));
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        stockFilter.addActionListener(e -> applyFilters());
        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) statusLabel.setText(" ");
        });
        return panel;
    }

    private void addProduct() {
        AddProductDialog dialog = new AddProductDialog((JFrame) SwingUtilities.getWindowAncestor(this));
        dialog.setVisible(true);
        refreshData();
    }

    private void editProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            showStatus("Select a product to edit.", ViewStyles.MUTED);
            return;
        }
        int productId = (int) tableModel.getValueAt(row, 0);
        Product product = cachedProducts.stream().filter(p -> p.getProductId() == productId)
                .findFirst().orElse(null);
        if (product == null) {
            showStatus("The selected product is no longer available. Refresh and try again.", ViewStyles.RED);
            return;
        }
        EditProductDialog dialog = new EditProductDialog((JFrame) SwingUtilities.getWindowAncestor(this), product);
        dialog.setVisible(true);
        refreshData();
    }

    private void deleteProduct() {
        int row = productTable.getSelectedRow();
        if (row < 0) {
            showStatus("Select a product to delete.", ViewStyles.MUTED);
            return;
        }
        int productId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete this product? This action cannot be undone.", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            productDAO.deleteProduct(productId);
            refreshData();
            showStatus("Product deleted.", ViewStyles.GREEN);
        } catch (RuntimeException ex) {
            showStatus(ex.getMessage(), ViewStyles.RED);
        }
    }

    public void refreshData() {
        try {
            cachedProducts.clear();
            cachedProducts.addAll(productDAO.getAllProducts());
            applyFilters();
            statusLabel.setText(" ");
        } catch (RuntimeException e) {
            tableModel.setRowCount(0);
            statusLabel.setForeground(ViewStyles.RED);
            statusLabel.setText(e.getMessage());
            totalValue.setText("—");
            lowStockValue.setText("—");
            shownValue.setText("—");
        }
    }

    private void applyFilters() {
        if (tableModel == null || searchField == null || stockFilter == null) return;
        String query = searchField.getText().trim().toLowerCase();
        String filter = (String) stockFilter.getSelectedItem();
        tableModel.setRowCount(0);
        int low = 0;
        int shown = 0;
        for (Product p : cachedProducts) {
            boolean lowStock = p.getQuantity() <= p.getMinimumStock();
            boolean outOfStock = p.getQuantity() <= 0;
            if (lowStock) low++;
            String name = p.getProductName() == null ? "" : p.getProductName().toLowerCase();
            String sku = p.getSku() == null ? "" : p.getSku().toLowerCase();
            boolean matchesText = name.contains(query) || sku.contains(query);
            boolean matchesFilter = "Low stock".equals(filter) ? lowStock
                    : "Out of stock".equals(filter) ? outOfStock : true;
            if (matchesText && matchesFilter) {
                tableModel.addRow(new Object[]{p.getProductId(), p.getProductName(), p.getSku(),
                        p.getCategoryId(), p.getSupplierId(), p.getQuantity(), p.getMinimumStock(),
                        p.getPurchasePrice(), p.getSellingPrice()});
                shown++;
            }
        }
        totalValue.setText(String.valueOf(cachedProducts.size()));
        lowStockValue.setText(String.valueOf(low));
        shownValue.setText(String.valueOf(shown));
    }

    private void showStatus(String message, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText(message);
    }
}
