# Low-Latency Order Matching Engine

A stock-exchange-style order matching engine built with Java 21 and React/TypeScript. Simulates how financial exchanges match buy and sell orders in real time using price-time priority.

## What it does

- Submit **BUY** and **SELL** limit orders with a price and quantity
- The engine automatically matches compatible orders (e.g. a BUY at $100 matches a SELL at $100 or lower)
- The live order book updates instantly via **WebSocket** — no page refresh needed
- Every matched trade is recorded and displayed in the trade history

## How order matching works

Orders are matched using **price-time priority** — the same algorithm used by real stock exchanges:

1. A buy order matches against the **lowest available sell** price that is ≤ the buy price
2. A sell order matches against the **highest available buy** price that is ≥ the sell price
3. At the same price level, orders are filled **first-in, first-out (FIFO)**
4. Partial fills are supported — an order can be partially matched and the remainder sits in the book

## Tech stack

| Layer | Technology | Purpose |
|---|---|---|
| Backend | Java 21, Spring Boot 3.2 | REST API and WebSocket server |
| Order Book | `ConcurrentSkipListMap` | Lock-free, O(log n) price-level lookup |
| Real-time | Native WebSocket | Live order book streaming to all clients |
| Frontend | React 19, TypeScript, Vite | Interactive trading UI |

### Why `ConcurrentSkipListMap`?

The order book uses `ConcurrentSkipListMap` — a lock-free sorted data structure — instead of a plain `TreeMap`. This gives:
- **O(log n)** insertion and lookup for price levels
- Thread-safe reads without locking (important for concurrent order flow)
- Bids stored in **descending** order (highest first), asks in **ascending** order (lowest first)

## Project structure

```
order-matching-engine/
├── backend/
│   └── src/main/java/com/ordermatching/
│       ├── config/          # CORS + WebSocket configuration
│       ├── controller/      # REST endpoints (place, cancel, query)
│       ├── model/           # Order, Trade, OrderBookSnapshot
│       ├── service/         # Matching engine logic
│       └── websocket/       # WebSocket broadcast handler
└── frontend/
    └── src/
        ├── App.tsx          # Root layout + WebSocket connection
        ├── OrderForm.tsx    # Buy/sell order placement
        ├── OrderBook.tsx    # Live bid/ask table
        ├── TradeHistory.tsx # Executed trades log
        ├── api.ts           # REST API calls
        └── types.ts         # Shared TypeScript types
```

## REST API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/orders` | Place a new limit order |
| `DELETE` | `/api/orders/{id}` | Cancel an open order |
| `GET` | `/api/orderbook` | Get current order book snapshot |

**Place order request body:**
```json
{
  "side": "BUY",
  "price": 150.00,
  "quantity": 10
}
```

## Prerequisites

- **Java 21+** — [Download](https://adoptium.net/)
- **Node.js 18+** — [Download](https://nodejs.org/)
- **Maven** — bundled with most IDEs, or [install separately](https://maven.apache.org/install.html)

## Running the project

### 1. Start the backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows:
```bash
cd backend
mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

### 2. Start the frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

## Example usage

1. Place a SELL order: price `100.00`, quantity `50`
2. Place a BUY order: price `100.00`, quantity `30`
3. The engine instantly matches 30 units — the BUY is fully filled, the SELL has 20 remaining in the book
4. Watch the order book and trade history update live
