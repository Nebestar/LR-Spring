package com.example.demo;

public class TradeOrder {
    private static Long nextId = 1L;

    private Long id;
    private String ticker;          // SBER, GAZP, YDEX...
    private String operationType;   // Тип операции
    private String category;        // Категория
    private int quantity;           // Количество лотов
    private double price;           // Цена за лот
    private String expirationDate;  // Срок действия заявки
    private String comment;         // Комментарий к заявке
    private boolean executed;       // Исполнена, Ожидает

    public TradeOrder() {
        this.id = generateId();
        this.executed = false;
    }

    public TradeOrder(String ticker, String operationType, String category,
                      int quantity, double price, String expirationDate, String comment) {
        this.id = generateId();
        this.ticker = ticker;
        this.operationType = operationType;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.expirationDate = expirationDate;
        this.comment = comment;
        this.executed = false;
    }

    private static synchronized Long generateId() {
        return nextId++;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTicker() {
        return ticker;
    }
    public void setTicker(String ticker) {
        this.ticker = ticker;
    }
    public String getOperationType() {
        return operationType;
    }
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    public double getPrice() {
        return price;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public String getExpirationDate() {
        return expirationDate;
    }
    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }
    public String getComment() {
        return comment;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public boolean isExecuted() {
        return executed;
    }
    public void setExecuted(boolean executed) {
        this.executed = executed;
    }
    public double getTotalAmount() {
        return quantity * price;
    }
}