
package com.stockflow.view;

import com.stockflow.dao.ProductDAO;
import com.stockflow.model.Product;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class EditProductDialog extends JDialog {

    private JTextField nameField;
    private JTextField skuField;
    private JTextField categoryField;
    private JTextField supplierField;
    private JTextField quantityField;
    private JTextField minimumStockField;
    private JTextField purchasePriceField;
    private JTextField sellingPriceField;
    private JTextField descriptionField;

    private ProductDAO productDAO;
    private Product product;

    public EditProductDialog(JFrame parent, Product product) {

        super(parent, "Edit Product", true);

        this.product = product;
        this.productDAO = new ProductDAO();

        setSize(450, 550);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(9, 2, 10, 10));
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        nameField = new JTextField(product.getProductName());
        skuField = new JTextField(product.getSku());
        categoryField = new JTextField(String.valueOf(product.getCategoryId()));
        supplierField = new JTextField(String.valueOf(product.getSupplierId()));
        quantityField = new JTextField(String.valueOf(product.getQuantity()));
        minimumStockField = new JTextField(String.valueOf(product.getMinimumStock()));
        purchasePriceField = new JTextField(product.getPurchasePrice().toString());
        sellingPriceField = new JTextField(product.getSellingPrice().toString());
        descriptionField = new JTextField(
                product.getDescription() == null ? "" : product.getDescription());

        addField(formPanel, "Product Name:", nameField);
        addField(formPanel, "SKU:", skuField);
        addField(formPanel, "Category ID:", categoryField);
        addField(formPanel, "Supplier ID:", supplierField);
        addField(formPanel, "Quantity:", quantityField);
        addField(formPanel, "Minimum Stock:", minimumStockField);
        addField(formPanel, "Purchase Price:", purchasePriceField);
        addField(formPanel, "Selling Price:", sellingPriceField);
        addField(formPanel, "Description:", descriptionField);

        JButton updateButton = new JButton("Update Product");
        updateButton.addActionListener(e -> updateProduct());

        add(formPanel, BorderLayout.CENTER);
        add(updateButton, BorderLayout.SOUTH);
    }

    private void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void updateProduct() {

        try {
            String name = nameField.getText().trim();
            String sku = skuField.getText().trim();
            int categoryId = Integer.parseInt(categoryField.getText().trim());
            int supplierId = Integer.parseInt(supplierField.getText().trim());
            int quantity = Integer.parseInt(quantityField.getText().trim());
            int minimumStock = Integer.parseInt(minimumStockField.getText().trim());
            BigDecimal purchasePrice = new BigDecimal(purchasePriceField.getText().trim());
            BigDecimal sellingPrice = new BigDecimal(sellingPriceField.getText().trim());

            if (name.isEmpty() || sku.isEmpty()) {
                throw new IllegalArgumentException("Product name and SKU are required.");
            }
            if (categoryId <= 0 || supplierId <= 0 || quantity < 0 || minimumStock < 0
                    || purchasePrice.signum() < 0 || sellingPrice.signum() < 0) {
                throw new IllegalArgumentException(
                        "IDs must be positive and stock and prices cannot be negative.");
            }

            product.setProductName(name);
            product.setSku(sku);
            product.setCategoryId(categoryId);
            product.setSupplierId(supplierId);
            product.setQuantity(quantity);
            product.setMinimumStock(minimumStock);
            product.setPurchasePrice(purchasePrice);
            product.setSellingPrice(sellingPrice);
            product.setDescription(descriptionField.getText().trim());

            productDAO.updateProduct(product);

            JOptionPane.showMessageDialog(
                    this,
                    "Product updated successfully!"
            );

            dispose();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numeric values.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
