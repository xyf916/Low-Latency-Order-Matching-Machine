package com.ordermatching.model;

import java.util.List;

public record OrderBookSnapshot(
    List<PriceLevel> bids,
    List<PriceLevel> asks,
    List<Trade> recentTrades
) {
    public record PriceLevel(double price, int totalQuantity, int orderCount) {}
}
