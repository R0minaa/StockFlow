package com.stockflow;

import com.stockflow.dao.SupplierDAO;
import com.stockflow.model.Supplier;

import java.sql.SQLException;
import java.util.List;

public class SupplierTest {

    public static void main(String[] args) {

        SupplierDAO supplierDAO = new SupplierDAO();

        try {
            // Display all suppliers
            List<Supplier> suppliers = supplierDAO.getAllSuppliers();

            System.out.println("\nSuppliers in database:");

            for (Supplier item : suppliers) {
                System.out.println(
                    item.getSupplierId() + " - " +
                    item.getSupplierName() + " - " +
                    item.getContactPerson() + " - " +
                    item.getPhone() + " - " +
                    item.getEmail() + " - " +
                    item.getAddress()
                );
            }
        } catch (SQLException e) {
            System.out.println("Supplier operation failed!");
            e.printStackTrace();
        }
    }
}
