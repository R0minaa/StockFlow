package com.stockflow.model;

import java.math.BigDecimal;

public class Product {

    private int productId;
    private String productName;
    private String sku;
    private int categoryId;
    private int supplierId;
    private int quantity;
    private int minimumStock;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private String description;

    public Product(int productId, String productName, String sku,
                   int categoryId, int supplierId, int quantity,
                   int minimumStock, BigDecimal purchasePrice,
                   BigDecimal sellingPrice, String description) {

        this.productId = productId;
        this.productName = productName;
        this.sku = sku;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.description = description;
    }

    public Product(String productName, String sku, int categoryId,
                   int supplierId, int quantity, int minimumStock,
                   BigDecimal purchasePrice, BigDecimal sellingPrice,
                   String description) {

        this.productName = productName;
        this.sku = sku;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.description = description;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSku() {
        return sku;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public String getDescription() {
        return description;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setMinimumStock(int minimumStock) {
        this.minimumStock = minimumStock;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}