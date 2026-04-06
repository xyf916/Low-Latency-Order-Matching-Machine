package com.ordermatching.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ordermatching.model.*;
import com.ordermatching.websocket.OrderBookWebSocketHandler;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class OrderBookService {

    private final ConcurrentSkipListMap<Double, ConcurrentLinkedQueue<Order>> bids =
        new ConcurrentSkipListMap<>(Comparator.reverseOrder());

    private final ConcurrentSkipListMap<Double, ConcurrentLinkedQueue<Order>> asks =
        new ConcurrentSkipListMap<>();

    private final Map<String, Order> allOrders = new ConcurrentHashMap<>();
    private final List<Trade> recentTrades = new CopyOnWriteArrayList<>();
    private final AtomicLong tradeIdCounter = new AtomicLong(0);

    private final OrderBookWebSocketHandler webSocketHandler;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OrderBookService(OrderBookWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    public synchronized Map<String, Object> placeOrder(OrderSide side, double price, int quantity) {
        Order order = new Order(side, price, quantity);
        allOrders.put(order.getId(), order);

        List<Trade> trades = match(order);

        if (order.getRemainingQuantity() > 0 && order.getStatus() != OrderStatus.CANCELLED) {
            ConcurrentSkipListMap<Double, ConcurrentLinkedQueue<Order>> book =
                side == OrderSide.BUY ? bids : asks;
            book.computeIfAbsent(order.getPrice(), k -> new ConcurrentLinkedQueue<>()).add(order);
        }

        broadcast();

        return Map.of("order", order, "trades", trades);
    }

    private List<Trade> match(Order incoming) {
        List<Trade> trades = new ArrayList<>();

        ConcurrentSkipListMap<Double, ConcurrentLinkedQueue<Order>> oppositeBook =
            incoming.getSide() == OrderSide.BUY ? asks : bids;

        while (!oppositeBook.isEmpty() && incoming.getRemainingQuantity() > 0) {
            Map.Entry<Double, ConcurrentLinkedQueue<Order>> bestEntry = oppositeBook.firstEntry();
            double bestPrice = bestEntry.getKey();

            boolean priceMatches = incoming.getSide() == OrderSide.BUY
                ? incoming.getPrice() >= bestPrice
                : incoming.getPrice() <= bestPrice;

            if (!priceMatches) break;

            ConcurrentLinkedQueue<Order> queue = bestEntry.getValue();

            while (!queue.isEmpty() && incoming.getRemainingQuantity() > 0) {
                Order resting = queue.peek();
                int qty = Math.min(incoming.getRemainingQuantity(), resting.getRemainingQuantity());

                String buyId  = incoming.getSide() == OrderSide.BUY ? incoming.getId() : resting.getId();
                String sellId = incoming.getSide() == OrderSide.SELL ? incoming.getId() : resting.getId();

                Trade trade = new Trade(tradeIdCounter.incrementAndGet(), buyId, sellId, bestPrice, qty);
                trades.add(trade);
                recentTrades.add(0, trade);
                if (recentTrades.size() > 50) recentTrades.remove(recentTrades.size() - 1);

                incoming.fill(qty);
                resting.fill(qty);

                if (resting.getRemainingQuantity() == 0) queue.poll();
            }

            if (queue.isEmpty()) oppositeBook.remove(bestPrice);
        }

        return trades;
    }

    public synchronized boolean cancelOrder(String orderId) {
        Order order = allOrders.get(orderId);
        if (order == null || order.getStatus() == OrderStatus.FILLED || order.getStatus() == OrderStatus.CANCELLED) {
            return false;
        }

        ConcurrentSkipListMap<Double, ConcurrentLinkedQueue<Order>> book =
            order.getSide() == OrderSide.BUY ? bids : asks;

        ConcurrentLinkedQueue<Order> queue = book.get(order.getPrice());
        if (queue != null) {
            queue.remove(order);
            if (queue.isEmpty()) book.remove(order.getPrice());
        }

        order.setStatus(OrderStatus.CANCELLED);
        broadcast();
        return true;
    }

    public OrderBookSnapshot getSnapshot() {
        List<OrderBookSnapshot.PriceLevel> bidLevels = bids.entrySet().stream()
            .limit(10)
            .map(e -> new OrderBookSnapshot.PriceLevel(
                e.getKey(),
                e.getValue().stream().mapToInt(Order::getRemainingQuantity).sum(),
                e.getValue().size()
            ))
            .toList();

        List<OrderBookSnapshot.PriceLevel> askLevels = asks.entrySet().stream()
            .limit(10)
            .map(e -> new OrderBookSnapshot.PriceLevel(
                e.getKey(),
                e.getValue().stream().mapToInt(Order::getRemainingQuantity).sum(),
                e.getValue().size()
            ))
            .toList();

        return new OrderBookSnapshot(bidLevels, askLevels, recentTrades.stream().limit(20).toList());
    }

    public List<Trade> getRecentTrades() {
        return recentTrades.stream().limit(20).toList();
    }

    private void broadcast() {
        try {
            String json = objectMapper.writeValueAsString(getSnapshot());
            webSocketHandler.broadcast(json);
        } catch (Exception ignored) {}
    }
}
