import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { CurrentUser, Role, TokenResponse } from './auth.models';

const TOKEN_KEY = 'psych.accessToken';

/**
 * Single source of truth for "who is logged in".
 *
 * The token is the state; everything else (current user, isLoggedIn) is DERIVED from it with
 * computed(), so the pieces can never disagree.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  private readonly _token = signal<string | null>(null);
  private expiryTimer?: ReturnType<typeof setTimeout>;

  /** Raw token, for the interceptor. Read-only to the outside world. */
  readonly token = this._token.asReadonly();
  readonly currentUser = computed(() => {
    const token = this._token();
    return token ? decodeUser(token) : null;
  });
  readonly isLoggedIn = computed(() => this.currentUser() !== null);

  constructor() {
    // Survive a page refresh: restore a stored token if it's still valid.
    const stored = readStorage();
    if (stored) {
      this.setToken(stored);
    }
  }

  login(email: string, password: string): Observable<CurrentUser> {
    return this.http
      .post<TokenResponse>('/api/v1/auth/login', { email, password })
      .pipe(
        tap((res) => this.setToken(res.accessToken)),
        map(() => this.currentUser()!),
      );
  }

  /** New patients only: the backend always creates a PATIENT account. */
  register(fullName: string, email: string, password: string): Observable<CurrentUser> {
    return this.http
      .post<TokenResponse>('/api/v1/auth/register', { fullName, email, password })
      .pipe(
        tap((res) => this.setToken(res.accessToken)),
        map(() => this.currentUser()!),
      );
  }

  logout(): void {
    clearTimeout(this.expiryTimer);
    this._token.set(null);
    writeStorage(null);
  }

  private setToken(token: string): void {
    const user = decodeUser(token);
    const msLeft = user ? user.expiresAt.getTime() - Date.now() : 0;
    if (!user || msLeft <= 0) {
      this.logout();
      return;
    }
    this._token.set(token);
    writeStorage(token);

    // Log out automatically the moment the token expires, instead of waiting for a 401.
    clearTimeout(this.expiryTimer);
    this.expiryTimer = setTimeout(() => this.logout(), msLeft);
  }
}

/**
 * Reads the claims from a JWT. This does NOT verify the signature (only the server can, it has
 * the secret). That's fine: the UI only uses this to decide what to show; the API still checks
 * the token on every request, so a faked token gets you a pretty UI and 401s, nothing more.
 */
export function decodeUser(token: string): CurrentUser | null {
  try {
    const payload = token.split('.')[1];
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
    const claims = JSON.parse(json) as { sub: string; email: string; role: Role; exp: number };
    return {
      id: Number(claims.sub),
      email: claims.email,
      role: claims.role,
      expiresAt: new Date(claims.exp * 1000),
    };
  } catch {
    return null;
  }
}

// localStorage can throw (private mode, blocked storage), so every access is guarded.
function readStorage(): string | null {
  try {
    return localStorage.getItem(TOKEN_KEY);
  } catch {
    return null;
  }
}

function writeStorage(token: string | null): void {
  try {
    if (token) {
      localStorage.setItem(TOKEN_KEY, token);
    } else {
      localStorage.removeItem(TOKEN_KEY);
    }
  } catch {
    // ignore: the user just won't stay logged in across refreshes
  }
}
