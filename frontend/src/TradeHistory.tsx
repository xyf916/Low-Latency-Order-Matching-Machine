import type { Trade } from './types'

interface Props {
  trades: Trade[]
}

export default function TradeHistory({ trades }: Props) {
  return (
    <div className="panel">
      <h2>Trade History</h2>
      {trades.length === 0 ? (
        <p className="empty">No trades yet — place matching buy/sell orders</p>
      ) : (
        <table className="book-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Price</th>
              <th>Qty</th>
              <th>Buy Order</th>
              <th>Sell Order</th>
            </tr>
          </thead>
          <tbody>
            {trades.map(t => (
              <tr key={t.id}>
                <td>{t.id}</td>
                <td>{t.price.toFixed(2)}</td>
                <td>{t.quantity}</td>
                <td className="order-id">{t.buyOrderId}</td>
                <td className="order-id">{t.sellOrderId}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
