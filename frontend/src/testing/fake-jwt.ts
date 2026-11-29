import { Role } from '../app/core/auth/auth.models';

/** Builds an unsigned JWT-shaped string for tests. The frontend never verifies signatures. */
export function fakeJwt(
  claims: Partial<{ sub: string; email: string; role: Role; exp: number }> = {},
): string {
  const payload = {
    sub: '1',
    email: 'ana@clinic.test',
    role: 'PSYCHOLOGIST',
    exp: Math.floor(Date.now() / 1000) + 3600, // valid for 1 hour
    ...claims,
  };
  const encode = (o: object) =>
    btoa(JSON.stringify(o)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  return `${encode({ alg: 'HS256' })}.${encode(payload)}.fake-signature`;
}
