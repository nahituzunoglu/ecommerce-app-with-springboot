const BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080';

// Tüm backend istekleri buradan geçer. Token varsa Authorization başlığına kendisi ekler.
export async function api(path, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  if (body) headers['Content-Type'] = 'application/json';
  const token = localStorage.getItem('token');
  if (auth && token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }

  if (!res.ok) {
    let message = 'Bir hata oluştu';
    if (data && data.errors) message = Object.values(data.errors).join(', ');
    else if (data && data.message) message = data.message;
    else if (res.status === 403) message = 'Bu işlem için giriş yapmalısın ya da yetkin yok';
    const err = new Error(message);
    err.status = res.status;
    throw err;
  }
  return data;
}

export const money = (n) =>
  new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(n ?? 0);
