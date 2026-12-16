package com.stockflow.dao;

import com.stockflow.config.DatabaseConnection;
import com.stockflow.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    // Add a new category
    public void addCategory(Category category) throws SQLException {

        String sql = "INSERT INTO categories (category_name, description) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, category.getCategoryName());
            statement.setString(2, category.getDescription());

            statement.executeUpdate();
        }
    }

    // Get all categories
    public List<Category> getAllCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT * FROM categories";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Category category = new Category(
                    resultSet.getInt("category_id"),
                    resultSet.getString("category_name"),
                    resultSet.getString("description")
                );

                categories.add(category);
            }
        }

        return categories;
    }

    // Delete a category
    public void deleteCategory(int categoryId) throws SQLException {

        String sql = "DELETE FROM categories WHERE category_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, categoryId);
            statement.executeUpdate();
        }
    }
    // Update an existing category
public void updateCategory(Category category) throws SQLException {

    String sql = "UPDATE categories SET category_name = ?, description = ? WHERE category_id = ?";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, category.getCategoryName());
        statement.setString(2, category.getDescription());
        statement.setInt(3, category.getCategoryId());

        statement.executeUpdate();
    }
}
}