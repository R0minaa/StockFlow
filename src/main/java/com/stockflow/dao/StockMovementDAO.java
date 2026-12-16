
package com.stockflow.dao;

import com.stockflow.config.DatabaseConnection;
import com.stockflow.model.StockMovement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockMovementDAO {

    public void recordMovement(int productId, String type,
                               int quantity, String notes) throws SQLException {

        if (quantity <= 0) {
            throw new SQLException("Quantity must be greater than zero.");
        }

        if (!"IN".equals(type) && !"OUT".equals(type)) {
            throw new SQLException("Invalid movement type.");
        }

        String selectSql =
                "SELECT quantity FROM products WHERE product_id = ? FOR UPDATE";

        String updateSql =
                "UPDATE products SET quantity = ? WHERE product_id = ?";

        String insertSql =
                "INSERT INTO stock_movements " +
                "(product_id, movement_type, quantity, notes) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int currentQuantity;

                try (PreparedStatement select = connection.prepareStatement(selectSql)) {
                    select.setInt(1, productId);

                    try (ResultSet rs = select.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Product not found.");
                        }

                        currentQuantity = rs.getInt("quantity");
                    }
                }

                int newQuantity;

                if (type.equals("IN")) {
                    try {
                        newQuantity = Math.addExact(currentQuantity, quantity);
                    } catch (ArithmeticException e) {
                        throw new SQLException("The resulting stock is too large.", e);
                    }
                } else {
                    if (currentQuantity < quantity) {
                        throw new SQLException("Not enough stock available.");
                    }

                    newQuantity = currentQuantity - quantity;
                }

                try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                    update.setInt(1, newQuantity);
                    update.setInt(2, productId);
                    update.executeUpdate();
                }

                try (PreparedStatement insert = connection.prepareStatement(insertSql)) {
                    insert.setInt(1, productId);
                    insert.setString(2, type);
                    insert.setInt(3, quantity);
                    insert.setString(4, notes);
                    insert.executeUpdate();
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    
public List<StockMovement> getAllMovements() throws SQLException {

    List<StockMovement> movements = new ArrayList<>();

    String sql = """
        SELECT sm.movement_id,
               sm.product_id,
               p.product_name,
               sm.movement_type,
               sm.quantity,
               sm.movement_date,
               sm.notes
        FROM stock_movements sm
        JOIN products p ON sm.product_id = p.product_id
        ORDER BY sm.movement_date DESC
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        while (rs.next()) {
         StockMovement movement = new StockMovement(
        rs.getInt("movement_id"),
        rs.getInt("product_id"),
        rs.getString("product_name"),
        rs.getString("movement_type"),
        rs.getInt("quantity"),
        rs.getTimestamp("movement_date"),
        rs.getString("notes")
);

            movements.add(movement);
        }
    }

    return movements;
}

}
