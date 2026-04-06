package com.ordermatching.model;

import java.time.Instant;
import java.util.UUID;

public class Order {
    private final String id;
    private final OrderSide side;
    private final double price;
    private final int quantity;
    private int remainingQuantity;
    private OrderStatus status;
    private final long timestamp;

    public Order(OrderSide side, double price, int quantity) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.remainingQuantity = quantity;
        this.status = OrderStatus.OPEN;
        this.timestamp = Instant.now().toEpochMilli();
    }

    public void fill(int qty) {
        remainingQuantity -= qty;
        if (remainingQuantity == 0) status = OrderStatus.FILLED;
        else if (remainingQuantity < quantity) status = OrderStatus.PARTIAL;
    }

    public String getId() { return id; }
    public OrderSide getSide() { return side; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getRemainingQuantity() { return remainingQuantity; }
    public OrderStatus getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
