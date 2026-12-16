
package com.stockflow.model;

import java.sql.Timestamp;

public class StockMovement {

    private int movementId;
    private int productId;
    private String productName;
    private String movementType;
    private int quantity;
    private Timestamp movementDate;
    private String notes;

    public StockMovement(int movementId, int productId, String productName,
                         String movementType, int quantity,
                         Timestamp movementDate, String notes) {

        this.movementId = movementId;
        this.productId = productId;
        this.productName = productName;
        this.movementType = movementType;
        this.quantity = quantity;
        this.movementDate = movementDate;
        this.notes = notes;
    }

    public int getMovementId() {
        return movementId;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public Timestamp getMovementDate() {
        return movementDate;
    }

    public String getNotes() {
        return notes;
    }
}
