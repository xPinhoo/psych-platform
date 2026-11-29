import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { fakeJwt } from '../../../testing/fake-jwt';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
  });

  it('logs in, stores the token and exposes the current user', () => {
    const auth = TestBed.inject(AuthService);
    const http = TestBed.inject(HttpTestingController);
    const token = fakeJwt({ sub: '7', email: 'ana@clinic.test', role: 'PSYCHOLOGIST' });

    auth.login('ana@clinic.test', 'pw').subscribe();
    const req = http.expectOne('/api/v1/auth/login');
    expect(req.request.body).toEqual({ email: 'ana@clinic.test', password: 'pw' });
    req.flush({ accessToken: token, expiresAt: new Date().toISOString() });

    expect(auth.isLoggedIn()).toBe(true);
    expect(auth.currentUser()?.id).toBe(7);
    expect(auth.currentUser()?.role).toBe('PSYCHOLOGIST');
    expect(localStorage.getItem('psych.accessToken')).toBe(token);
  });

  it('restores a valid token from storage after a page refresh', () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ email: 'rita@clinic.test', role: 'PATIENT' }));

    const auth = TestBed.inject(AuthService);

    expect(auth.currentUser()?.email).toBe('rita@clinic.test');
  });

  it('ignores an expired token in storage', () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ exp: Math.floor(Date.now() / 1000) - 60 }));

    const auth = TestBed.inject(AuthService);

    expect(auth.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('psych.accessToken')).toBeNull();
  });

  it('logout clears state and storage', () => {
    localStorage.setItem('psych.accessToken', fakeJwt());
    const auth = TestBed.inject(AuthService);

    auth.logout();

    expect(auth.isLoggedIn()).toBe(false);
    expect(localStorage.getItem('psych.accessToken')).toBeNull();
  });
});
