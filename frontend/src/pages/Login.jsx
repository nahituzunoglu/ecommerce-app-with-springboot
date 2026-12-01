import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import { useApp } from '../state.jsx';

export default function Login() {
  const { login, notify } = useApp();
  const nav = useNavigate();
  const [register, setRegister] = useState(false);
  const [form, setForm] = useState({ username: '', email: '', password: '', tcNo: '' });
  const [busy, setBusy] = useState(false);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    try {
      if (register) {
        const body = { username: form.username, email: form.email, password: form.password };
        if (form.tcNo) body.tcNo = form.tcNo;
        await api('/api/users', { method: 'POST', body, auth: false });
      }
      await login(form.email, form.password);
      notify('Hoş geldin!');
      nav('/');
    } catch (err) {
      notify(err.status === 401 ? 'E-posta veya şifre hatalı' : err.message, 'err');
    } finally { setBusy(false); }
  }

  return (
    <form className="panel narrow" onSubmit={submit}>
      <h1>{register ? 'Hesap oluştur' : 'Giriş yap'}</h1>
      {register && (
        <label>Kullanıcı adı
          <input required value={form.username} onChange={set('username')} />
        </label>
      )}
      <label>E-posta
        <input required type="email" value={form.email} onChange={set('email')} autoComplete="email" />
      </label>
      <label>Şifre {register && <small>(en az 6 karakter)</small>}
        <input required type="password" minLength={register ? 6 : 1} value={form.password}
          onChange={set('password')} autoComplete={register ? 'new-password' : 'current-password'} />
      </label>
      {register && (
        <label>T.C. kimlik no <small>(isteğe bağlı)</small>
          <input maxLength={11} value={form.tcNo} onChange={set('tcNo')} />
        </label>
      )}
      <button className="btn wide" disabled={busy}>{register ? 'Hesap oluştur' : 'Giriş yap'}</button>
      <button type="button" className="link" onClick={() => setRegister(!register)}>
        {register ? 'Hesabın var mı? Giriş yap' : 'Hesabın yok mu? Hesap oluştur'}
      </button>
    </form>
  );
}
