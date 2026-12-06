// Cliente HTTP único do front. TODA chamada ao backend passa por aqui.
// - Base URL configurável por VITE_API_URL (padrão http://localhost:8080)
// - Envia o token JWT no cabeçalho Authorization: Bearer <token>
// - Converte erros do backend ({ mensagem, campos }) em ApiError
import { mockRequest } from './mock.js';

export const BASE_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/$/, '');
// "npm run dev:mock" roda o Vite em modo "mock"; ou ligue com VITE_USE_MOCK=true.
export const USE_MOCK = import.meta.env.MODE === 'mock' || import.meta.env.VITE_USE_MOCK === 'true';

const TOKEN_KEY = 'moneylab.token';

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token);
}
export function clearToken() {
  localStorage.removeItem(TOKEN_KEY);
}

// Chamado quando o backend responde 401 com um token salvo (token expirou ou é inválido).
let onUnauthorized = null;
export function setOnUnauthorized(fn) {
  onUnauthorized = fn;
}

export class ApiError extends Error {
  constructor(status, body) {
    super(body?.mensagem || `Erro ${status}`);
    this.status = status;
    this.campos = body?.campos || null;
  }
}

function parse(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

export async function request(method, path, body) {
  const token = getToken();

  if (USE_MOCK) {
    const res = await mockRequest(method, path, body, token);
    return handle(res.status, res.body, token);
  }

  const headers = { Accept: 'application/json' };
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;

  let res;
  try {
    res = await fetch(BASE_URL + path, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, {
      mensagem: `Não foi possível falar com o backend em ${BASE_URL}. Ele está rodando? O CORS está liberado para http://localhost:5173?`,
    });
  }
  const text = await res.text();
  const data = text ? parse(text) : null;
  return handle(res.status, data ?? (text ? { mensagem: text } : null), token);
}

function handle(status, data, token) {
  if (status === 401 && token) {
    clearToken();
    onUnauthorized?.();
  }
  if (status >= 200 && status < 300) return status === 204 ? null : data;
  throw new ApiError(status, data);
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body ?? {}),
  put: (path, body) => request('PUT', path, body ?? {}),
  patch: (path, body) => request('PATCH', path, body ?? {}),
  del: (path) => request('DELETE', path),
};
