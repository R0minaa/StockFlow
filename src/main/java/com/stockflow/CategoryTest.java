package com.stockflow;

import com.stockflow.dao.CategoryDAO;
import com.stockflow.model.Category;

import java.sql.SQLException;
import java.util.List;

public class CategoryTest {

    public static void main(String[] args) {

        CategoryDAO categoryDAO = new CategoryDAO();

        try {
            // Display all categories
            List<Category> categories = categoryDAO.getAllCategories();

            System.out.println("\nCategories in database:");

            for (Category item : categories) {
                System.out.println(
                    item.getCategoryId() + " - " +
                    item.getCategoryName() + " - " +
                    item.getDescription()
                );
            }

        } catch (SQLException e) {
            System.out.println("Category operation failed!");
            e.printStackTrace();
        }
    }
}
