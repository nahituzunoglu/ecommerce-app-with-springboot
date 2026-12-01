import { useEffect, useState } from 'react';
import { api, money } from '../api';
import { useApp } from '../state.jsx';
import { STATUS } from './Orders.jsx';

const NEXT = { PAID: 'SHIPPED', SHIPPED: 'DELIVERED' };
const NEXT_LABEL = { SHIPPED: 'Kargoya ver', DELIVERED: 'Teslim edildi olarak işaretle' };
const blank = { name: '', price: '', stockQuantity: '', categoryId: '', imageUrl: '' };

export default function Admin() {
  const { notify } = useApp();
  const [tab, setTab] = useState('products');
  const [cats, setCats] = useState([]);
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [form, setForm] = useState(blank);
  const [editId, setEditId] = useState(null);
  const [catName, setCatName] = useState('');

  const loadCats = () => api('/api/categories', { auth: false }).then(setCats);
  const loadProducts = () => api('/api/products?size=100', { auth: false }).then((d) => setProducts(d.content));
  const loadOrders = () => api('/api/admin/orders').then((o) => setOrders([...o].reverse()));
  const fail = (e) => notify(e.message, 'err');

  useEffect(() => { loadCats().catch(fail); loadProducts().catch(fail); loadOrders().catch(fail); }, []); // eslint-disable-line

  async function saveProduct(e) {
    e.preventDefault();
    const body = { name: form.name, price: Number(form.price), stockQuantity: Number(form.stockQuantity), categoryId: form.categoryId, imageUrl: form.imageUrl.trim() || null };
    try {
      if (editId) await api(`/api/products/${editId}`, { method: 'PUT', body });
      else await api('/api/products', { method: 'POST', body });
      notify(editId ? 'Ürün güncellendi' : 'Ürün eklendi');
      setForm(blank); setEditId(null); loadProducts();
    } catch (err) { fail(err); }
  }
  function edit(p) {
    setEditId(p.id);
    setForm({ name: p.name, price: p.price, stockQuantity: p.stockQuantity, categoryId: p.categoryId || '', imageUrl: p.imageUrl || '' });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  async function del(p) {
    if (!window.confirm(`${p.name} silinsin mi?`)) return;
    try { await api(`/api/products/${p.id}`, { method: 'DELETE' }); notify('Ürün silindi'); loadProducts(); }
    catch (err) { notify('Silinemedi: ürün bir sepette ya da siparişte kullanılıyor olabilir', 'err'); }
  }
  async function addCat(e) {
    e.preventDefault();
    try { await api('/api/categories', { method: 'POST', body: { name: catName } }); setCatName(''); notify('Kategori eklendi, artık ürün ekleyebilirsin'); loadCats(); }
    catch (err) { fail(err); }
  }
  async function advance(o) {
    try { await api(`/api/admin/orders/${o.id}/status`, { method: 'PUT', body: { status: NEXT[o.orderStatus] } }); loadOrders(); }
    catch (err) { fail(err); }
  }

  return (
    <>
      <h1>Yönetim</h1>
      <div className="tabs" role="tablist">
        {[['products', 'Ürünler'], ['categories', 'Kategoriler'], ['orders', 'Siparişler']].map(([k, l]) => (
          <button key={k} role="tab" aria-selected={tab === k} className={tab === k ? 'on' : ''} onClick={() => setTab(k)}>{l}</button>
        ))}
      </div>

      {tab === 'products' && (
        <>
          <form className="panel subform" onSubmit={saveProduct}>
            <h2>{editId ? 'Ürünü düzenle' : 'Yeni ürün'}</h2>
            <input required placeholder="Ürün adı" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
            <div className="row">
              <input required type="number" min="0.01" step="0.01" placeholder="Fiyat ₺" value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} />
              <input required type="number" min="0" placeholder="Stok" value={form.stockQuantity} onChange={(e) => setForm({ ...form, stockQuantity: e.target.value })} />
            </div>
            <select required value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
              <option value="">{cats.length ? 'Kategori seç' : 'Henüz kategori yok'}</option>
              {cats.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
            {cats.length === 0 && (
              <p className="hint">Ürün eklemek için önce bir kategori gerekli. <button type="button" className="link" onClick={() => setTab('categories')}>Kategori ekle</button></p>
            )}
            <input type="url" placeholder="Fotoğraf adresi (https://...)" value={form.imageUrl} onChange={(e) => setForm({ ...form, imageUrl: e.target.value })} />
            {form.imageUrl && <img className="preview" src={form.imageUrl} alt="Önizleme" onError={(e) => { e.currentTarget.style.display = 'none'; }} onLoad={(e) => { e.currentTarget.style.display = 'block'; }} />}
            <div className="row">
              <button className="btn">{editId ? 'Değişiklikleri kaydet' : 'Ürünü ekle'}</button>
              {editId && <button type="button" className="btn ghost" onClick={() => { setEditId(null); setForm(blank); }}>Vazgeç</button>}
            </div>
          </form>
          <div className="panel">
            <table>
              <thead><tr><th /><th>Ürün</th><th>Kategori</th><th>Fiyat</th><th>Stok</th><th /></tr></thead>
              <tbody>
                {products.map((p) => (
                  <tr key={p.id}>
                    <td>{p.imageUrl ? <img className="thumb" src={p.imageUrl} alt="" /> : null}</td>
                    <td>{p.name}</td><td>{p.categoryName}</td><td>{money(p.price)}</td><td>{p.stockQuantity}</td>
                    <td className="actions">
                      <button className="link" onClick={() => edit(p)}>Düzenle</button>
                      <button className="link danger" onClick={() => del(p)}>Sil</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {tab === 'categories' && (
        <div className="panel narrow">
          <form className="row" onSubmit={addCat}>
            <input required placeholder="Kategori adı" value={catName} onChange={(e) => setCatName(e.target.value)} />
            <button className="btn">Ekle</button>
          </form>
          <ul className="lines compact">{cats.map((c) => <li key={c.id}>{c.name}</li>)}</ul>
        </div>
      )}

      {tab === 'orders' && (
        orders.length === 0 ? <p className="muted">Henüz sipariş yok.</p> :
        orders.map((o) => (
          <article className="panel order" key={o.id}>
            <header>
              <div>
                <strong>{o.user?.username}</strong> <span className="muted small">{o.user?.email}</span><br />
                <span className="muted small">{new Date(o.orderDate).toLocaleString('tr-TR')} · #{o.id.slice(0, 8)}</span>
              </div>
              <span className={`badge ${o.orderStatus}`}>{STATUS[o.orderStatus] || o.orderStatus}</span>
            </header>
            <p className="muted small">{o.shippingAddress}</p>
            <div className="total"><span>Toplam</span><strong>{money(o.totalPrice)}</strong></div>
            {NEXT[o.orderStatus] && <button className="btn" onClick={() => advance(o)}>{NEXT_LABEL[NEXT[o.orderStatus]]}</button>}
          </article>
        ))
      )}
    </>
  );
}
