import { API_URL } from '../config';

const TOKEN_KEY = 'cinevault_token';

export const tokenStorage = {
  get: () => localStorage.getItem(TOKEN_KEY),
  set: (token) => localStorage.setItem(TOKEN_KEY, token),
  clear: () => localStorage.removeItem(TOKEN_KEY),
};

export class ApiError extends Error {
  constructor(status, message, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

let unauthorizedHandler = null;

export function setUnauthorizedHandler(handler) {
  unauthorizedHandler = handler;
}

function defaultMessage(status) {
  switch (status) {
    case 401:
      return 'Oturumunuz sona erdi. Lütfen tekrar giriş yapın.';
    case 403:
      return 'Bu işlem için yetkiniz yok.';
    case 404:
      return 'İstenen kayıt bulunamadı.';
    case 429:
      return 'Çok fazla deneme yaptınız. Lütfen biraz bekleyin.';
    default:
      return status >= 500
        ? 'Sunucu hatası oluştu. Lütfen daha sonra tekrar deneyin.'
        : 'İstek başarısız oldu.';
  }
}

export async function request(path, { method = 'GET', body, auth = true } = {}) {
  const headers = {};
  const hasBody = body !== undefined;
  if (hasBody) {
    headers['Content-Type'] = 'application/json';
  }

  const token = tokenStorage.get();
  if (auth && token) {
    headers.Authorization = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${API_URL}${path}`, {
      method,
      headers,
      body: hasBody ? JSON.stringify(body) : undefined,
    });
  } catch {
    throw new ApiError(0, 'Sunucuya ulaşılamadı. Bağlantınızı kontrol edin.');
  }

  if (response.status === 204) {
    return null;
  }

  let data = null;
  const text = await response.text();
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    if (response.status === 401 && auth && token && unauthorizedHandler) {
      unauthorizedHandler();
    }
    throw new ApiError(
      response.status,
      data?.message || defaultMessage(response.status),
      data?.validationErrors || null
    );
  }

  return data;
}