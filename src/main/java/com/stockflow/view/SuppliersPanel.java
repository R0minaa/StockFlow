package com.stockflow.view;

import com.stockflow.dao.SupplierDAO;
import com.stockflow.model.Supplier;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SuppliersPanel extends JPanel {

    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final List<Supplier> suppliers = new ArrayList<>();
    private JTable supplierTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel countLabel;
    private JLabel statusLabel;

    public SuppliersPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ViewStyles.BACKGROUND);
        setBorder(new EmptyBorder(22, 26, 24, 26));

        JButton addButton = new JButton("+  Add supplier");
        ViewStyles.styleButton(addButton, ViewStyles.Tone.PRIMARY);
        addButton.addActionListener(e -> addSupplier());
        add(ViewStyles.pageHeader("Supplier directory", "Keep supplier contacts and delivery details in one place.", addButton),
                BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(createToolbar(), BorderLayout.NORTH);
        content.add(createTable(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        statusLabel.setForeground(ViewStyles.MUTED);
        add(statusLabel, BorderLayout.SOUTH);
        refreshData();
    }

    private JPanel createToolbar() {
        JPanel bar = ViewStyles.card();
        bar.setLayout(new BorderLayout(12, 0));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JLabel searchLabel = new JLabel("Find a supplier");
        searchLabel.setForeground(ViewStyles.MUTED);
        searchField = new JTextField(20);
        ViewStyles.styleField(searchField);
        left.add(searchLabel);
        left.add(searchField);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        right.setOpaque(false);
        countLabel = new JLabel("0 suppliers");
        countLabel.setFont(new Font("Arial", Font.BOLD, 11));
        countLabel.setForeground(ViewStyles.MUTED);
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        ViewStyles.styleButton(editButton, ViewStyles.Tone.SECONDARY);
        ViewStyles.styleButton(deleteButton, ViewStyles.Tone.DANGER);
        editButton.addActionListener(e -> editSupplier());
        deleteButton.addActionListener(e -> deleteSupplier());
        right.add(countLabel);
        right.add(editButton);
        right.add(deleteButton);
        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        searchField.addActionListener(e -> applyFilter());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        return bar;
    }

    private JPanel createTable() {
        JPanel card = ViewStyles.card();
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableModel = new DefaultTableModel(new String[]{
                "ID", "Supplier", "Contact person", "Phone", "Email", "Address"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        supplierTable = new JTable(tableModel);
        ViewStyles.styleTable(supplierTable);
        JScrollPane scroll = new JScrollPane(supplierTable);
        scroll.setBorder(BorderFactory.createLineBorder(ViewStyles.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            suppliers.clear();
            suppliers.addAll(supplierDAO.getAllSuppliers());
            statusLabel.setForeground(ViewStyles.MUTED);
            applyFilter();
        } catch (SQLException e) {
            tableModel.setRowCount(0);
            countLabel.setText("—");
            showStatus("Could not load suppliers: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void applyFilter() {
        if (tableModel == null || searchField == null) return;
        String query = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        int shown = 0;
        for (Supplier supplier : suppliers) {
            if (matches(supplier.getSupplierName(), query)
                    || matches(supplier.getContactPerson(), query)
                    || matches(supplier.getPhone(), query)
                    || matches(supplier.getEmail(), query)
                    || matches(supplier.getAddress(), query)) {
                tableModel.addRow(new Object[]{supplier.getSupplierId(), supplier.getSupplierName(),
                        supplier.getContactPerson(), supplier.getPhone(), supplier.getEmail(), supplier.getAddress()});
                shown++;
            }
        }
        countLabel.setText(suppliers.size() + " total / " + shown + " shown");
        statusLabel.setText("Search by supplier, contact, phone, email, or address.");
    }

    private boolean matches(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }

    private void addSupplier() {
        JTextField[] fields = createSupplierFields(null);
        if (!showSupplierForm("Add supplier", fields)) return;
        String name = fields[0].getText().trim();
        if (name.isEmpty()) {
            showStatus("Supplier name is required.", ViewStyles.RED);
            return;
        }
        try {
            supplierDAO.addSupplier(new Supplier(name, value(fields[1]), value(fields[2]),
                    value(fields[3]), value(fields[4])));
            refreshData();
            showStatus("Supplier added successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not add supplier: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void editSupplier() {
        Supplier selected = getSelectedSupplier();
        if (selected == null) return;
        JTextField[] fields = createSupplierFields(selected);
        if (!showSupplierForm("Edit supplier", fields)) return;
        String name = fields[0].getText().trim();
        if (name.isEmpty()) {
            showStatus("Supplier name is required.", ViewStyles.RED);
            return;
        }
        try {
            supplierDAO.updateSupplier(new Supplier(selected.getSupplierId(), name,
                    value(fields[1]), value(fields[2]), value(fields[3]), value(fields[4])));
            refreshData();
            showStatus("Supplier updated successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not update supplier: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private JTextField[] createSupplierFields(Supplier supplier) {
        JTextField[] fields = new JTextField[5];
        String[] values = supplier == null ? new String[5] : new String[]{
                supplier.getSupplierName(), supplier.getContactPerson(), supplier.getPhone(),
                supplier.getEmail(), supplier.getAddress()};
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new JTextField(values[i] == null ? "" : values[i], 22);
            ViewStyles.styleField(fields[i]);
        }
        return fields;
    }

    private boolean showSupplierForm(String title, JTextField[] fields) {
        Object[] form = {"Supplier name", fields[0], "Contact person", fields[1],
                "Phone", fields[2], "Email", fields[3], "Address", fields[4]};
        return JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    private String value(JTextField field) {
        return field.getText().trim();
    }

    private void deleteSupplier() {
        Supplier selected = getSelectedSupplier();
        if (selected == null) return;
        int result = JOptionPane.showConfirmDialog(this,
                "Delete supplier '" + selected.getSupplierName() + "'?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (result != JOptionPane.YES_OPTION) return;
        try {
            supplierDAO.deleteSupplier(selected.getSupplierId());
            refreshData();
            showStatus("Supplier deleted successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not delete supplier. It may be linked to products: " + e.getMessage(),
                    ViewStyles.RED);
        }
    }

    private Supplier getSelectedSupplier() {
        int row = supplierTable.getSelectedRow();
        if (row < 0) {
            showStatus("Select a supplier first.", ViewStyles.MUTED);
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return suppliers.stream().filter(s -> s.getSupplierId() == id).findFirst().orElse(null);
    }

    private void showStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }
}
