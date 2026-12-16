package com.stockflow.dao;

import com.stockflow.config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {

    public int getTotalProducts() {
        return getCount("SELECT COUNT(*) FROM products");
    }

    public int getTotalCategories() {
        return getCount("SELECT COUNT(*) FROM categories");
    }

    public int getTotalSuppliers() {
        return getCount("SELECT COUNT(*) FROM suppliers");
    }

    public int getLowStockProducts() {
        return getCount(
            "SELECT COUNT(*) FROM products WHERE quantity <= minimum_stock"
        );
    }

    private int getCount(String sql) {

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Could not load dashboard data: " + e.getMessage(), e);
        }
        throw new IllegalStateException("Could not load dashboard data.");
    }
}
