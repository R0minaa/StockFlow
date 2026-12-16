package com.stockflow.view;

import com.stockflow.config.DatabaseConnection;
import com.stockflow.dao.StockMovementDAO;
import com.stockflow.model.StockMovement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockMovementsPanel extends JPanel {

    private final StockMovementDAO movementDAO = new StockMovementDAO();
    private final List<StockMovement> movements = new ArrayList<>();
    private JComboBox<ProductOption> productCombo;
    private JComboBox<String> typeCombo;
    private JComboBox<String> movementFilter;
    private JTextField quantityField;
    private JTextField notesField;
    private JTable movementTable;
    private DefaultTableModel tableModel;
    private JLabel totalValue;
    private JLabel inValue;
    private JLabel outValue;
    private JLabel statusLabel;

    public StockMovementsPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ViewStyles.BACKGROUND);
        setBorder(new EmptyBorder(22, 26, 24, 26));

        add(ViewStyles.pageHeader("Stock activity",
                "Record incoming stock and outgoing orders with a complete audit trail.", null),
                BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 13));
        body.setOpaque(false);
        body.add(createTopSection(), BorderLayout.NORTH);
        body.add(createMovementTable(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setForeground(ViewStyles.MUTED);
        add(statusLabel, BorderLayout.SOUTH);
        refreshData();
    }

    private JPanel createTopSection() {
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel metrics = new JPanel(new GridLayout(1, 3, 12, 0));
        metrics.setOpaque(false);
        metrics.setPreferredSize(new Dimension(900, 72));
        totalValue = new JLabel("0");
        inValue = new JLabel("0");
        outValue = new JLabel("0");
        metrics.add(metricCard("TOTAL MOVEMENTS", totalValue, ViewStyles.BLUE));
        metrics.add(metricCard("STOCK IN", inValue, ViewStyles.GREEN));
        metrics.add(metricCard("STOCK OUT", outValue, ViewStyles.RED));
        top.add(metrics);
        top.add(Box.createVerticalStrut(12));
        top.add(createEntryForm());
        return top;
    }

    private JPanel metricCard(String title, JLabel value, Color accent) {
        JPanel card = ViewStyles.card();
        card.setLayout(new BorderLayout(8, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, accent),
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(ViewStyles.BORDER),
                        new EmptyBorder(8, 13, 8, 13))));
        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setForeground(ViewStyles.MUTED);
        value.setFont(new Font("Arial", Font.BOLD, 20));
        value.setForeground(ViewStyles.INK);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel createEntryForm() {
        JPanel card = ViewStyles.card();
        card.setLayout(new BorderLayout(12, 8));
        JLabel title = new JLabel("Record a movement");
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(ViewStyles.INK);

        JPanel controls = new JPanel(new GridLayout(1, 5, 10, 0));
        controls.setOpaque(false);
        productCombo = new JComboBox<>();
        productCombo.setPreferredSize(new Dimension(205, 36));
        ViewStyles.styleCombo(productCombo);
        typeCombo = new JComboBox<>(new String[]{"IN", "OUT"});
        ViewStyles.styleCombo(typeCombo);
        quantityField = new JTextField(7);
        ViewStyles.styleField(quantityField);
        quantityField.setPreferredSize(new Dimension(85, 36));
        notesField = new JTextField(15);
        ViewStyles.styleField(notesField);
        notesField.setPreferredSize(new Dimension(190, 36));

        JButton recordButton = new JButton("Record movement");
        ViewStyles.styleButton(recordButton, ViewStyles.Tone.PRIMARY);
        recordButton.addActionListener(e -> recordMovement());

        controls.add(fieldGroup("Product", productCombo));
        controls.add(fieldGroup("Direction", typeCombo));
        controls.add(fieldGroup("Quantity", quantityField));
        controls.add(fieldGroup("Note", notesField));
        controls.add(fieldGroup(" ", recordButton));

        card.add(title, BorderLayout.NORTH);
        card.add(controls, BorderLayout.CENTER);
        return card;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(ViewStyles.MUTED);
        return label;
    }

    private JPanel fieldGroup(String title, JComponent field) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);
        group.add(label(title), BorderLayout.NORTH);
        group.add(field, BorderLayout.CENTER);
        return group;
    }

    private JPanel createMovementTable() {
        JPanel card = ViewStyles.card();
        card.setLayout(new BorderLayout(0, 10));
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel title = new JLabel("Movement history");
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(ViewStyles.INK);
        movementFilter = new JComboBox<>(new String[]{"All movements", "Stock in", "Stock out"});
        ViewStyles.styleCombo(movementFilter);
        movementFilter.addActionListener(e -> applyMovementFilter());
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(movementFilter, BorderLayout.EAST);

        tableModel = new DefaultTableModel(new String[]{
                "ID", "Product", "Direction", "Quantity", "Date", "Notes"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        movementTable = new JTable(tableModel);
        ViewStyles.styleTable(movementTable);
        movementTable.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!selected) {
                    cell.setForeground("IN".equals(value) ? ViewStyles.GREEN : ViewStyles.RED);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return cell;
            }
        });
        JScrollPane scroll = new JScrollPane(movementTable);
        scroll.setBorder(BorderFactory.createLineBorder(ViewStyles.BORDER));
        card.add(toolbar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private void loadProducts() {
        productCombo.removeAllItems();
        String sql = "SELECT product_id, product_name FROM products ORDER BY product_name";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                productCombo.addItem(new ProductOption(rs.getInt("product_id"),
                        rs.getString("product_name")));
            }
        } catch (SQLException e) {
            showStatus("Could not load products: " + e.getMessage(), ViewStyles.RED);
        }
    }

    public void refreshData() {
        loadProducts();
        loadMovements();
    }

    private void recordMovement() {
        ProductOption selected = (ProductOption) productCombo.getSelectedItem();
        if (selected == null) {
            showStatus("Add a product before recording a stock movement.", ViewStyles.MUTED);
            return;
        }
        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());
            movementDAO.recordMovement(selected.id, (String) typeCombo.getSelectedItem(),
                    quantity, notesField.getText().trim());
            quantityField.setText("");
            notesField.setText("");
            refreshData();
            showStatus("Stock movement recorded successfully.", ViewStyles.GREEN);
        } catch (NumberFormatException e) {
            showStatus("Enter a whole number greater than zero.", ViewStyles.RED);
        } catch (SQLException | RuntimeException e) {
            showStatus("Could not record movement: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void loadMovements() {
        try {
            movements.clear();
            movements.addAll(movementDAO.getAllMovements());
            int in = (int) movements.stream().filter(m -> "IN".equals(m.getMovementType())).count();
            int out = movements.size() - in;
            totalValue.setText(String.valueOf(movements.size()));
            inValue.setText(String.valueOf(in));
            outValue.setText(String.valueOf(out));
            applyMovementFilter();
        } catch (SQLException e) {
            tableModel.setRowCount(0);
            showStatus("Could not load movement history: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void applyMovementFilter() {
        if (tableModel == null || movementFilter == null) return;
        String filter = (String) movementFilter.getSelectedItem();
        tableModel.setRowCount(0);
        for (StockMovement movement : movements) {
            if ("Stock in".equals(filter) && !"IN".equals(movement.getMovementType())) continue;
            if ("Stock out".equals(filter) && !"OUT".equals(movement.getMovementType())) continue;
            tableModel.addRow(new Object[]{movement.getMovementId(), movement.getProductName(),
                    movement.getMovementType(), movement.getQuantity(), movement.getMovementDate(),
                    movement.getNotes()});
        }
    }

    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }

    private static class ProductOption {
        private final int id;
        private final String name;
        private ProductOption(int id, String name) { this.id = id; this.name = name; }
        @Override
        public String toString() { return name; }
    }
}
