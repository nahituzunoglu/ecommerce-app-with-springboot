import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { api, money } from '../api';
import { useApp } from '../state.jsx';

const emptyAddr = { title: '', city: '', district: '', fullAddress: '', phone: '' };

export default function Checkout() {
  const { cart, refreshCart, notify } = useApp();
  const nav = useNavigate();
  const [addresses, setAddresses] = useState([]);
  const [addressId, setAddressId] = useState('');
  const [adding, setAdding] = useState(false);
  const [addr, setAddr] = useState(emptyAddr);
  const [card, setCard] = useState('');
  const [busy, setBusy] = useState(false);

  const load = () => api('/api/addresses').then((a) => {
    setAddresses(a);
    if (a.length && !addressId) setAddressId(a[0].id);
    if (!a.length) setAdding(true);
  }).catch((e) => notify(e.message, 'err'));

  useEffect(() => { load(); }, []); // eslint-disable-line

  async function saveAddress(e) {
    e.preventDefault();
    try {
      const created = await api('/api/addresses', { method: 'POST', body: addr });
      setAddr(emptyAddr); setAdding(false); setAddressId(created.id);
      await load();
    } catch (err) { notify(err.message, 'err'); }
  }

  async function deleteAddress(id) {
    try { await api(`/api/addresses/${id}`, { method: 'DELETE' }); if (id === addressId) setAddressId(''); load(); }
    catch (err) { notify(err.message, 'err'); }
  }

  async function pay(e) {
    e.preventDefault();
    if (!addressId) { notify('Teslimat adresi seç', 'err'); return; }
    setBusy(true);
    let order;
    try {
      order = await api('/orders/checkout', { method: 'POST', body: { addressId } });
    } catch (err) { notify(err.message, 'err'); setBusy(false); return; }
    await refreshCart();
    try {
      await api(`/orders/${order.id}/pay`, { method: 'POST', body: { cardNumber: card } });
      notify('Ödeme alındı, siparişin hazırlanıyor');
    } catch (err) {
      notify(`${err.message}. Siparişin kaydedildi, Siparişlerim sayfasından tekrar ödeyebilirsin`, 'err');
    }
    nav('/siparisler');
  }

  if (!cart || !cart.items?.length) {
    return <div className="empty"><h2>Sepetin boş</h2><Link to="/" className="btn">Ürünlere göz at</Link></div>;
  }

  return (
    <div className="two">
      <section className="panel">
        <h1>Teslimat adresi</h1>
        {addresses.map((a) => (
          <label key={a.id} className={`choice ${addressId === a.id ? 'on' : ''}`}>
            <input type="radio" name="addr" checked={addressId === a.id} onChange={() => setAddressId(a.id)} />
            <span>
              <strong>{a.title}</strong><br />
              {a.fullAddress}, {a.district}/{a.city}<br />
              <small>{a.phone}</small>
            </span>
            <button type="button" className="link danger" onClick={() => deleteAddress(a.id)}>Sil</button>
          </label>
        ))}
        {!adding && <button className="link" onClick={() => setAdding(true)}>Yeni adres ekle</button>}
        {adding && (
          <form onSubmit={saveAddress} className="subform">
            <input required placeholder="Adres adı (Ev, İş)" value={addr.title} onChange={(e) => setAddr({ ...addr, title: e.target.value })} />
            <div className="row">
              <input required placeholder="İl" value={addr.city} onChange={(e) => setAddr({ ...addr, city: e.target.value })} />
              <input required placeholder="İlçe" value={addr.district} onChange={(e) => setAddr({ ...addr, district: e.target.value })} />
            </div>
            <input required placeholder="Açık adres" value={addr.fullAddress} onChange={(e) => setAddr({ ...addr, fullAddress: e.target.value })} />
            <input required placeholder="Telefon" value={addr.phone} onChange={(e) => setAddr({ ...addr, phone: e.target.value })} />
            <button className="btn">Adresi kaydet</button>
          </form>
        )}
      </section>

      <form className="panel" onSubmit={pay}>
        <h1>Ödeme</h1>
        <ul className="lines compact">
          {cart.items.map((i) => (
            <li key={i.id}><span>{i.productName} × {i.quantity}</span><span>{money(i.subTotal)}</span></li>
          ))}
        </ul>
        <div className="total"><span>Toplam</span><strong>{money(cart.totalPrice)}</strong></div>
        <label>Kart numarası
          <input required inputMode="numeric" pattern="\d{16}" maxLength={16} placeholder="16 haneli"
            value={card} onChange={(e) => setCard(e.target.value.replace(/\D/g, ''))} />
        </label>
        <p className="muted small">Bu bir demo: gerçek ödeme alınmaz, kart numarası saklanmaz. 0000 ile biten kartlar reddedilir.</p>
        <button className="btn wide" disabled={busy}>{busy ? 'İşleniyor…' : `${money(cart.totalPrice)} öde`}</button>
      </form>
    </div>
  );
}
