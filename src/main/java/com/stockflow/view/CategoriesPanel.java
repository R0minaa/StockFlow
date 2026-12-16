package com.stockflow.view;

import com.stockflow.dao.CategoryDAO;
import com.stockflow.model.Category;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriesPanel extends JPanel {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final List<Category> categories = new ArrayList<>();
    private JTable categoryTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JLabel countLabel;
    private JLabel statusLabel;

    public CategoriesPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(ViewStyles.BACKGROUND);
        setBorder(new EmptyBorder(22, 26, 24, 26));

        JButton addButton = new JButton("+  Add category");
        ViewStyles.styleButton(addButton, ViewStyles.Tone.PRIMARY);
        addButton.addActionListener(e -> addCategory());
        add(ViewStyles.pageHeader("Category library", "Organize your inventory into clear product groups.", addButton),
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
        JLabel searchLabel = new JLabel("Search categories");
        searchLabel.setForeground(ViewStyles.MUTED);
        searchField = new JTextField(20);
        ViewStyles.styleField(searchField);
        left.add(searchLabel);
        left.add(searchField);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        right.setOpaque(false);
        countLabel = new JLabel("0 categories");
        countLabel.setFont(new Font("Arial", Font.BOLD, 11));
        countLabel.setForeground(ViewStyles.MUTED);
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        ViewStyles.styleButton(editButton, ViewStyles.Tone.SECONDARY);
        ViewStyles.styleButton(deleteButton, ViewStyles.Tone.DANGER);
        editButton.addActionListener(e -> editCategory());
        deleteButton.addActionListener(e -> deleteCategory());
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
        tableModel = new DefaultTableModel(new String[]{"ID", "Category name", "Description"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        categoryTable = new JTable(tableModel);
        ViewStyles.styleTable(categoryTable);
        JScrollPane scroll = new JScrollPane(categoryTable);
        scroll.setBorder(BorderFactory.createLineBorder(ViewStyles.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        try {
            categories.clear();
            categories.addAll(categoryDAO.getAllCategories());
            statusLabel.setForeground(ViewStyles.MUTED);
            applyFilter();
        } catch (SQLException e) {
            tableModel.setRowCount(0);
            statusLabel.setForeground(ViewStyles.RED);
            statusLabel.setText("Could not load categories: " + e.getMessage());
            countLabel.setText("—");
        }
    }

    private void applyFilter() {
        if (tableModel == null || searchField == null) return;
        String query = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        int shown = 0;
        for (Category category : categories) {
            String name = category.getCategoryName() == null ? "" : category.getCategoryName();
            String description = category.getDescription() == null ? "" : category.getDescription();
            if (name.toLowerCase().contains(query) || description.toLowerCase().contains(query)) {
                tableModel.addRow(new Object[]{category.getCategoryId(), name, description});
                shown++;
            }
        }
        countLabel.setText(categories.size() + " total / " + shown + " shown");
        statusLabel.setText("Select a row to edit or delete a category.");
    }

    private void addCategory() {
        JTextField nameField = new JTextField(22);
        JTextField descriptionField = new JTextField(22);
        Object[] fields = {"Category name", nameField, "Description", descriptionField};
        int result = JOptionPane.showConfirmDialog(this, fields, "Add category",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showStatus("Category name is required.", ViewStyles.RED);
            return;
        }
        try {
            categoryDAO.addCategory(new Category(name, descriptionField.getText().trim()));
            refreshData();
            showStatus("Category added successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not add category: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void editCategory() {
        Category selected = getSelectedCategory();
        if (selected == null) return;
        JTextField nameField = new JTextField(selected.getCategoryName(), 22);
        JTextField descriptionField = new JTextField(
                selected.getDescription() == null ? "" : selected.getDescription(), 22);
        Object[] fields = {"Category name", nameField, "Description", descriptionField};
        int result = JOptionPane.showConfirmDialog(this, fields, "Edit category",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showStatus("Category name is required.", ViewStyles.RED);
            return;
        }
        try {
            categoryDAO.updateCategory(new Category(selected.getCategoryId(), name,
                    descriptionField.getText().trim()));
            refreshData();
            showStatus("Category updated successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not update category: " + e.getMessage(), ViewStyles.RED);
        }
    }

    private void deleteCategory() {
        Category selected = getSelectedCategory();
        if (selected == null) return;
        int result = JOptionPane.showConfirmDialog(this,
                "Delete category '" + selected.getCategoryName() + "'?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (result != JOptionPane.YES_OPTION) return;
        try {
            categoryDAO.deleteCategory(selected.getCategoryId());
            refreshData();
            showStatus("Category deleted successfully.", ViewStyles.GREEN);
        } catch (SQLException e) {
            showStatus("Could not delete category. It may be used by products: " + e.getMessage(),
                    ViewStyles.RED);
        }
    }

    private Category getSelectedCategory() {
        int row = categoryTable.getSelectedRow();
        if (row < 0) {
            showStatus("Select a category first.", ViewStyles.MUTED);
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return categories.stream().filter(c -> c.getCategoryId() == id).findFirst().orElse(null);
    }

    private void showStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }
}
