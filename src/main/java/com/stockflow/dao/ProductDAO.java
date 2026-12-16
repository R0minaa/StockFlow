
package com.stockflow.dao;

import com.stockflow.config.DatabaseConnection;
import com.stockflow.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Add a new product
    public void addProduct(Product product) {
        String sql = "INSERT INTO products (product_name, sku, category_id, supplier_id, quantity, minimum_stock, purchase_price, selling_price, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getSku());
            stmt.setInt(3, product.getCategoryId());
            stmt.setInt(4, product.getSupplierId());
            stmt.setInt(5, product.getQuantity());
            stmt.setInt(6, product.getMinimumStock());
            stmt.setBigDecimal(7, product.getPurchasePrice());
            stmt.setBigDecimal(8, product.getSellingPrice());
            stmt.setString(9, product.getDescription());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save product: " + e.getMessage(), e);
        }
    }

    // Get all products
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("sku"),
                    rs.getInt("category_id"),
                    rs.getInt("supplier_id"),
                    rs.getInt("quantity"),
                    rs.getInt("minimum_stock"),
                    rs.getBigDecimal("purchase_price"),
                    rs.getBigDecimal("selling_price"),
                    rs.getString("description")
                );

                products.add(product);
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not load products: " + e.getMessage(), e);
        }

        return products;
    }

    // Update a product
    public void updateProduct(Product product) {
        String sql = "UPDATE products SET product_name = ?, sku = ?, category_id = ?, supplier_id = ?, quantity = ?, minimum_stock = ?, purchase_price = ?, selling_price = ?, description = ? WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getProductName());
            stmt.setString(2, product.getSku());
            stmt.setInt(3, product.getCategoryId());
            stmt.setInt(4, product.getSupplierId());
            stmt.setInt(5, product.getQuantity());
            stmt.setInt(6, product.getMinimumStock());
            stmt.setBigDecimal(7, product.getPurchasePrice());
            stmt.setBigDecimal(8, product.getSellingPrice());
            stmt.setString(9, product.getDescription());
            stmt.setInt(10, product.getProductId());

            if (stmt.executeUpdate() == 0) {
                throw new IllegalStateException("Product was not found.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not update product: " + e.getMessage(), e);
        }
    }

    // Delete a product
    public void deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, productId);
            if (stmt.executeUpdate() == 0) {
                throw new IllegalStateException("Product was not found.");
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete product: " + e.getMessage(), e);
        }
    }
}
