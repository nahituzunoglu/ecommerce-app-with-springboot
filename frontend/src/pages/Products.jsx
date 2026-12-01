import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, money } from '../api';
import { useApp } from '../state.jsx';

export default function Products() {
  const { user, notify, refreshCart } = useApp();
  const nav = useNavigate();
  const [cats, setCats] = useState([]);
  const [f, setF] = useState({ keyword: '', categoryId: '', minPrice: '', maxPrice: '' });
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [qty, setQty] = useState({});

  useEffect(() => {
    api('/api/categories', { auth: false }).then(setCats).catch(() => {});
  }, []);

  // Filtre değişince 300ms bekleyip backend'e sorar (her tuşta istek atmasın)
  useEffect(() => {
    const t = setTimeout(() => {
      const p = new URLSearchParams({ page, size: 12 });
      Object.entries(f).forEach(([k, v]) => v !== '' && p.set(k, v));
      setLoading(true);
      api('/api/products?' + p, { auth: false })
        .then(setData)
        .catch((e) => notify(e.message, 'err'))
        .finally(() => setLoading(false));
    }, 300);
    return () => clearTimeout(t);
  }, [f, page, notify]);

  const setFilter = (k, v) => { setF({ ...f, [k]: v }); setPage(0); };

  async function add(p) {
    if (!user) { nav('/giris'); return; }
    try {
      await api('/carts/add', { method: 'POST', body: { productId: p.id, quantity: qty[p.id] || 1 } });
      await refreshCart();
      notify(`${p.name} sepete eklendi`);
    } catch (e) { notify(e.message, 'err'); }
  }

  const items = data?.content || [];

  return (
    <>
      <section className="filters" aria-label="Ürünleri filtrele">
        <input className="search" type="search" placeholder="Ürün ya da kategori ara"
          value={f.keyword} onChange={(e) => setFilter('keyword', e.target.value)} />
        <select value={f.categoryId} onChange={(e) => setFilter('categoryId', e.target.value)}>
          <option value="">Tüm kategoriler</option>
          {cats.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <input type="number" min="0" placeholder="En az ₺" value={f.minPrice}
          onChange={(e) => setFilter('minPrice', e.target.value)} />
        <input type="number" min="0" placeholder="En çok ₺" value={f.maxPrice}
          onChange={(e) => setFilter('maxPrice', e.target.value)} />
      </section>

      {loading && !data ? <p className="muted">Ürünler yükleniyor…</p> :
        items.length === 0 ? (
          <div className="empty">
            <h2>Aramana uyan ürün yok</h2>
            <p>Filtreleri temizleyip tekrar dene.</p>
            <button className="btn" onClick={() => { setF({ keyword: '', categoryId: '', minPrice: '', maxPrice: '' }); setPage(0); }}>
              Filtreleri temizle
            </button>
          </div>
        ) : (
          <div className="grid">
            {items.map((p) => (
              <article className="card" key={p.id}>
                <div className="photo">
                  {p.imageUrl
                    ? <img src={p.imageUrl} alt={p.name} loading="lazy" onError={(e) => { e.currentTarget.style.display = 'none'; }} />
                    : <span>{p.name.slice(0, 1)}</span>}
                </div>
                <div className="card-top">
                  <span className="cat">{p.categoryName || 'Kategorisiz'}</span>
                  <h3>{p.name}</h3>
                  <p className={p.stockQuantity <= 3 ? 'stock low' : 'stock'}>
                    {p.stockQuantity === 0 ? 'Tükendi' : p.stockQuantity <= 3 ? `Son ${p.stockQuantity} adet` : `${p.stockQuantity} adet stokta`}
                  </p>
                </div>
                <div className="card-bottom">
                  <span className="tag">{money(p.price)}</span>
                  <div className="buy">
                    <input type="number" min="1" max={p.stockQuantity} aria-label="Adet"
                      value={qty[p.id] || 1}
                      onChange={(e) => setQty({ ...qty, [p.id]: Math.max(1, Number(e.target.value)) })} />
                    <button className="btn" disabled={p.stockQuantity === 0} onClick={() => add(p)}>Sepete ekle</button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        )}

      {data && data.totalPages > 1 && (
        <div className="pager">
          <button className="btn ghost" disabled={data.first} onClick={() => setPage(page - 1)}>Önceki</button>
          <span>{data.number + 1} / {data.totalPages}</span>
          <button className="btn ghost" disabled={data.last} onClick={() => setPage(page + 1)}>Sonraki</button>
        </div>
      )}
    </>
  );
}
