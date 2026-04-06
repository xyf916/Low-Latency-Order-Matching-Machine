package com.ordermatching.model;

import java.time.Instant;

public class Trade {
    private final long id;
    private final String buyOrderId;
    private final String sellOrderId;
    private final double price;
    private final int quantity;
    private final long timestamp;

    public Trade(long id, String buyOrderId, String sellOrderId, double price, int quantity) {
        this.id = id;
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = Instant.now().toEpochMilli();
    }

    public long getId() { return id; }
    public String getBuyOrderId() { return buyOrderId; }
    public String getSellOrderId() { return sellOrderId; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public long getTimestamp() { return timestamp; }
}
