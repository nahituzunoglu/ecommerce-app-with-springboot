import { Link } from 'react-router-dom';
import { api, money } from '../api';
import { useApp } from '../state.jsx';

export default function Cart() {
  const { cart, refreshCart, notify } = useApp();
  const items = cart?.items || [];

  async function remove(productId) {
    try { await api(`/carts/remove/${productId}`, { method: 'DELETE' }); await refreshCart(); }
    catch (e) { notify(e.message, 'err'); }
  }

  if (items.length === 0) {
    return (
      <div className="empty">
        <h2>Sepetin boş</h2>
        <p>Beğendiğin ürünleri sepete ekleyince burada görünür.</p>
        <Link to="/" className="btn">Ürünlere göz at</Link>
      </div>
    );
  }

  return (
    <div className="panel">
      <h1>Sepetim</h1>
      <ul className="lines">
        {items.map((i) => (
          <li key={i.id}>
            <div>
              <strong>{i.productName}</strong>
              <span className="muted"> {i.quantity} × {money(i.unitPrice)}</span>
            </div>
            <div className="line-end">
              <span className="tag small">{money(i.subTotal)}</span>
              <button className="link danger" onClick={() => remove(i.productId)}>Kaldır</button>
            </div>
          </li>
        ))}
      </ul>
      <div className="total"><span>Toplam</span><strong>{money(cart.totalPrice)}</strong></div>
      <Link to="/odeme" className="btn wide">Ödemeye geç</Link>
    </div>
  );
}
