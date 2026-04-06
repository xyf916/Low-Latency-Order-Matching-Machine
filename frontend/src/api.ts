import type { OrderSide, OrderBookSnapshot } from './types'

export async function placeOrder(side: OrderSide, price: number, quantity: number) {
  const res = await fetch('/api/orders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ side, price, quantity }),
  })
  return res.json()
}

export async function cancelOrder(id: string) {
  const res = await fetch(`/api/orders/${id}`, { method: 'DELETE' })
  return res.json()
}

export async function getOrderBook(): Promise<OrderBookSnapshot> {
  const res = await fetch('/api/orderbook')
  return res.json()
}
