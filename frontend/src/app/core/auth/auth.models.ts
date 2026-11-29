export type Role = 'ADMIN' | 'PSYCHOLOGIST' | 'PATIENT';

/** Response of POST /api/v1/auth/login and /register. */
export interface TokenResponse {
  accessToken: string;
  expiresAt: string;
}

/** The logged-in user, read from the token's claims. */
export interface CurrentUser {
  id: number;
  email: string;
  role: Role;
  expiresAt: Date;
}
