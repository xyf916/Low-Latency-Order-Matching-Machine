import { useState } from 'react'
import type { OrderSide } from './types'
import { placeOrder } from './api'

interface Props {
  onOrderPlaced: () => void
}

export default function OrderForm({ onOrderPlaced }: Props) {
  const [side, setSide] = useState<OrderSide>('BUY')
  const [price, setPrice] = useState('')
  const [quantity, setQuantity] = useState('')
  const [lastResult, setLastResult] = useState<string | null>(null)

  const handleSubmit = async () => {
    const p = parseFloat(price)
    const q = parseInt(quantity)
    if (!p || !q || p <= 0 || q <= 0) return

    const result = await placeOrder(side, p, q)
    const trades = result.trades?.length ?? 0
    setLastResult(
      trades > 0
        ? `Order ${result.order.id} placed — ${trades} trade(s) executed`
        : `Order ${result.order.id} placed — resting in book`
    )
    setPrice('')
    setQuantity('')
    onOrderPlaced()
  }

  return (
    <div className="panel">
      <h2>Place Order</h2>
      <div className="side-toggle">
        <button
          className={side === 'BUY' ? 'buy active' : 'buy'}
          onClick={() => setSide('BUY')}
        >BUY</button>
        <button
          className={side === 'SELL' ? 'sell active' : 'sell'}
          onClick={() => setSide('SELL')}
        >SELL</button>
      </div>
      <div className="form-row">
        <input
          type="number"
          placeholder="Price"
          value={price}
          onChange={e => setPrice(e.target.value)}
          min="0.01"
          step="0.01"
        />
        <input
          type="number"
          placeholder="Quantity"
          value={quantity}
          onChange={e => setQuantity(e.target.value)}
          min="1"
          step="1"
        />
        <button className={side === 'BUY' ? 'submit-buy' : 'submit-sell'} onClick={handleSubmit}>
          Submit
        </button>
      </div>
      {lastResult && <p className="result-msg">{lastResult}</p>}
    </div>
  )
}
