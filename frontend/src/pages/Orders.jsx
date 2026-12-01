import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api, money } from '../api';
import { useApp } from '../state.jsx';

export const STATUS = {
  CREATED: 'Oluşturuldu',
  PENDING_PAYMENT: 'Ödeme bekliyor',
  PAID: 'Ödendi',
  SHIPPED: 'Kargoda',
  DELIVERED: 'Teslim edildi',
  CANCELLED: 'İptal edildi',
};

export default function Orders() {
  const { notify } = useApp();
  const [orders, setOrders] = useState(null);
  const [cards, setCards] = useState({});

  const load = () => api('/orders/me').then((o) => setOrders([...o].reverse())).catch((e) => notify(e.message, 'err'));
  useEffect(() => { load(); }, []); // eslint-disable-line

  async function pay(id) {
    try {
      await api(`/orders/${id}/pay`, { method: 'POST', body: { cardNumber: cards[id] || '' } });
      notify('Ödeme alındı'); load();
    } catch (e) { notify(e.message, 'err'); }
  }
  async function cancel(id) {
    if (!window.confirm('Siparişi iptal etmek istiyor musun?')) return;
    try { await api(`/orders/${id}/cancel`, { method: 'PUT' }); notify('Sipariş iptal edildi'); load(); }
    catch (e) { notify(e.message, 'err'); }
  }

  if (!orders) return <p className="muted">Siparişler yükleniyor…</p>;
  if (orders.length === 0) {
    return <div className="empty"><h2>Henüz siparişin yok</h2><Link to="/" className="btn">Alışverişe başla</Link></div>;
  }

  return (
    <>
      <h1>Siparişlerim</h1>
      {orders.map((o) => (
        <article className="panel order" key={o.id}>
          <header>
            <div>
              <strong>{new Date(o.orderDate).toLocaleString('tr-TR')}</strong>
              <span className="muted small"> #{o.id.slice(0, 8)}</span>
            </div>
            <span className={`badge ${o.orderStatus}`}>{STATUS[o.orderStatus] || o.orderStatus}</span>
          </header>
          <ul className="lines compact">
            {o.orderItems?.map((i) => (
              <li key={i.id}><span>{i.quantity} adet <small className="muted">(ürün {i.productId?.slice(0, 8)})</small></span><span>{money(i.unitPrice * i.quantity)}</span></li>
            ))}
          </ul>
          {o.shippingAddress && <p className="muted small">Teslimat: {o.shippingAddress}</p>}
          <div className="total"><span>Toplam</span><strong>{money(o.totalPrice)}</strong></div>

          {o.orderStatus === 'PENDING_PAYMENT' && (
            <div className="row">
              <input placeholder="16 haneli kart no" inputMode="numeric" maxLength={16}
                value={cards[o.id] || ''} onChange={(e) => setCards({ ...cards, [o.id]: e.target.value.replace(/\D/g, '') })} />
              <button className="btn" onClick={() => pay(o.id)}>Şimdi öde</button>
            </div>
          )}
          {(o.orderStatus === 'PENDING_PAYMENT' || o.orderStatus === 'PAID') && (
            <button className="link danger" onClick={() => cancel(o.id)}>Siparişi iptal et</button>
          )}
        </article>
      ))}
    </>
  );
}
