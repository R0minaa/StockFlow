
package com.stockflow;

import com.stockflow.dao.ProductDAO;
import com.stockflow.model.Product;


public class ProductTest {

    public static void main(String[] args) {

        ProductDAO productDAO = new ProductDAO();

        // Get all products
System.out.println("\n--- Product List ---");

for (Product p : productDAO.getAllProducts()) {
    System.out.println(
        p.getProductId() + " | " +
        p.getProductName() + " | " +
        p.getSku() + " | " +
        p.getQuantity() + " | " +
        p.getSellingPrice()
    );
}
    }
    
    
}
