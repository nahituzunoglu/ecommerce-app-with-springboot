import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { api } from './api';

const Ctx = createContext(null);
export const useApp = () => useContext(Ctx);

export function AppProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem('user') || 'null'));
  const [cart, setCart] = useState(null);
  const [toast, setToast] = useState(null);

  const notify = useCallback((text, type = 'ok') => {
    setToast({ text, type });
    setTimeout(() => setToast(null), 3500);
  }, []);

  const refreshCart = useCallback(async () => {
    if (!localStorage.getItem('token')) { setCart(null); return; }
    try { setCart(await api('/carts/me')); } catch { setCart(null); }
  }, []);

  useEffect(() => { refreshCart(); }, [user, refreshCart]);

  async function login(email, password) {
    const res = await api('/api/auth/login', { method: 'POST', body: { email, password }, auth: false });
    localStorage.setItem('token', res.token);
    // Token'ın içinde rol yok; /me cevabında "ali@test.com - [ROLE_ADMIN]" yazıyor
    const me = await api('/api/auth/me');
    const u = { email: res.user.email, username: res.user.username, admin: String(me).includes('ROLE_ADMIN') };
    localStorage.setItem('user', JSON.stringify(u));
    setUser(u);
  }

  function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
    setCart(null);
  }

  return (
    <Ctx.Provider value={{ user, cart, login, logout, refreshCart, notify, toast }}>
      {children}
    </Ctx.Provider>
  );
}
