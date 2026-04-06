import { useEffect, useRef, useState } from 'react'
import type { OrderBookSnapshot } from './types'
import { getOrderBook } from './api'
import OrderForm from './OrderForm'
import OrderBook from './OrderBook'
import TradeHistory from './TradeHistory'
import './index.css'

export default function App() {
  const [snapshot, setSnapshot] = useState<OrderBookSnapshot | null>(null)
  const [connected, setConnected] = useState(false)
  const wsRef = useRef<WebSocket | null>(null)

  useEffect(() => {
    getOrderBook().then(setSnapshot)

    const ws = new WebSocket('ws://localhost:8080/ws/orderbook')
    wsRef.current = ws

    ws.onopen = () => setConnected(true)
    ws.onclose = () => setConnected(false)
    ws.onmessage = (e) => setSnapshot(JSON.parse(e.data))

    return () => ws.close()
  }, [])

  const refresh = () => getOrderBook().then(setSnapshot)

  return (
    <div className="app">
      <header>
        <h1>Order Matching Engine</h1>
        <span className={`dot ${connected ? 'live' : 'offline'}`}>
          {connected ? 'Live' : 'Connecting...'}
        </span>
      </header>
      <main>
        <OrderForm onOrderPlaced={refresh} />
        <OrderBook snapshot={snapshot} />
        <TradeHistory trades={snapshot?.recentTrades ?? []} />
      </main>
    </div>
  )
}
