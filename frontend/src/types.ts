export type OrderSide = 'BUY' | 'SELL'

export type PriceLevel = {
  price: number
  totalQuantity: number
  orderCount: number
}

export type Trade = {
  id: number
  buyOrderId: string
  sellOrderId: string
  price: number
  quantity: number
  timestamp: number
}

export type OrderBookSnapshot = {
  bids: PriceLevel[]
  asks: PriceLevel[]
  recentTrades: Trade[]
}
