import { config } from './config';
import { useAuth } from '@/store/auth';

export class ApiRequestError extends Error {
  constructor(public status: number, public code: string, message: string) { super(message); }
}

/** Typed fetch wrapper. Raw backend errors are mapped to a user-safe message. */
export async function api<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = useAuth.getState().accessToken;
  let res: Response;
  try {
    res = await fetch(`${config.apiUrl}/api/v1${path}`, {
      ...init,
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}), ...init.headers },
    });
  } catch {
    throw new ApiRequestError(0, 'NETWORK', "Can't reach Sangam. Check your connection and try again.");
  }
  if (res.status === 401) useAuth.getState().signOut();
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    throw new ApiRequestError(res.status, body?.code ?? 'ERROR', body?.message ?? 'Something went wrong. Try again.');
  }
  return res.status === 204 ? (undefined as T) : ((await res.json()) as T);
}
