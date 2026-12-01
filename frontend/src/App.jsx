import { Routes, Route, NavLink, Link, Navigate, useNavigate } from 'react-router-dom';
import { useApp } from './state.jsx';
import Products from './pages/Products.jsx';
import Login from './pages/Login.jsx';
import Cart from './pages/Cart.jsx';
import Checkout from './pages/Checkout.jsx';
import Orders from './pages/Orders.jsx';
import Admin from './pages/Admin.jsx';

function RequireAuth({ children }) {
  const { user } = useApp();
  return user ? children : <Navigate to="/giris" replace />;
}
function RequireAdmin({ children }) {
  const { user } = useApp();
  return user && user.admin ? children : <Navigate to="/" replace />;
}

export default function App() {
  const { user, cart, logout, toast } = useApp();
  const nav = useNavigate();
  const count = cart?.items?.reduce((s, i) => s + i.quantity, 0) || 0;

  return (
    <>
      <header className="bar">
        <Link to="/" className="brand">tezgâh</Link>
        <nav>
          <NavLink to="/" end>Ürünler</NavLink>
          {user && <NavLink to="/siparisler">Siparişlerim</NavLink>}
          {user?.admin && <NavLink to="/yonetim">Yönetim</NavLink>}
        </nav>
        <div className="bar-right">
          {user ? (
            <>
              <NavLink to="/sepet" className="cart-link">
                Sepet{count > 0 && <span className="count">{count}</span>}
              </NavLink>
              <span className="who">{user.username}</span>
              <button className="btn ghost" onClick={() => { logout(); nav('/'); }}>Çıkış yap</button>
            </>
          ) : (
            <Link to="/giris" className="btn">Giriş yap</Link>
          )}
        </div>
      </header>

      <main className="page">
        <Routes>
          <Route path="/" element={<Products />} />
          <Route path="/giris" element={<Login />} />
          <Route path="/sepet" element={<RequireAuth><Cart /></RequireAuth>} />
          <Route path="/odeme" element={<RequireAuth><Checkout /></RequireAuth>} />
          <Route path="/siparisler" element={<RequireAuth><Orders /></RequireAuth>} />
          <Route path="/yonetim" element={<RequireAdmin><Admin /></RequireAdmin>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>

      {toast && <div className={`toast ${toast.type}`} role="status">{toast.text}</div>}
    </>
  );
}
