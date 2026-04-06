package com.ordermatching.controller;

import com.ordermatching.model.*;
import com.ordermatching.service.OrderBookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderBookService orderBookService;

    public OrderController(OrderBookService orderBookService) {
        this.orderBookService = orderBookService;
    }

    @PostMapping("/orders")
    public Map<String, Object> placeOrder(@RequestBody OrderRequest request) {
        return orderBookService.placeOrder(request.side(), request.price(), request.quantity());
    }

    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Map<String, String>> cancelOrder(@PathVariable String id) {
        boolean cancelled = orderBookService.cancelOrder(id);
        if (cancelled) return ResponseEntity.ok(Map.of("status", "cancelled"));
        return ResponseEntity.badRequest().body(Map.of("error", "order not found or already closed"));
    }

    @GetMapping("/orderbook")
    public OrderBookSnapshot getOrderBook() {
        return orderBookService.getSnapshot();
    }

    public record OrderRequest(OrderSide side, double price, int quantity) {}
}
