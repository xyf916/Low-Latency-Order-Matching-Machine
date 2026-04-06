import type { OrderBookSnapshot } from './types'

interface Props {
  snapshot: OrderBookSnapshot | null
}

export default function OrderBook({ snapshot }: Props) {
  const bids = snapshot?.bids ?? []
  const asks = [...(snapshot?.asks ?? [])].reverse()

  return (
    <div className="panel">
      <h2>Order Book</h2>
      <table className="book-table">
        <thead>
          <tr>
            <th>Price</th>
            <th>Qty</th>
            <th>Orders</th>
            <th>Side</th>
          </tr>
        </thead>
        <tbody>
          {asks.map((a, i) => (
            <tr key={i} className="ask-row">
              <td>{a.price.toFixed(2)}</td>
              <td>{a.totalQuantity}</td>
              <td>{a.orderCount}</td>
              <td>SELL</td>
            </tr>
          ))}
          {asks.length > 0 && bids.length > 0 && (
            <tr className="spread-row">
              <td colSpan={4}>
                Spread: {(asks[asks.length - 1]?.price - bids[0]?.price).toFixed(2)}
              </td>
            </tr>
          )}
          {bids.map((b, i) => (
            <tr key={i} className="bid-row">
              <td>{b.price.toFixed(2)}</td>
              <td>{b.totalQuantity}</td>
              <td>{b.orderCount}</td>
              <td>BUY</td>
            </tr>
          ))}
          {bids.length === 0 && asks.length === 0 && (
            <tr><td colSpan={4} className="empty">No orders yet</td></tr>
          )}
        </tbody>
      </table>
    </div>
  )
}
