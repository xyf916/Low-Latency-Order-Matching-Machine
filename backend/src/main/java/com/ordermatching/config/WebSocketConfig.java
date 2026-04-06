package com.ordermatching.config;

import com.ordermatching.websocket.OrderBookWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final OrderBookWebSocketHandler handler;

    public WebSocketConfig(OrderBookWebSocketHandler handler) {
        this.handler = handler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/orderbook").setAllowedOriginPatterns("*");
    }
}
