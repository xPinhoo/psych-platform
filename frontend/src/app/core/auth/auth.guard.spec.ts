import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { fakeJwt } from '../../../testing/fake-jwt';
import { authGuard } from './auth.guard';

describe('authGuard', () => {
  function runGuard(url: string) {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient()] });
    // Functional guards use inject(), so they must run inside an injection context.
    return TestBed.runInInjectionContext(() =>
      authGuard({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot),
    );
  }

  beforeEach(() => localStorage.clear());

  it('lets logged-in users through', () => {
    localStorage.setItem('psych.accessToken', fakeJwt());

    expect(runGuard('/account')).toBe(true);
  });

  it('redirects logged-out users to /login and remembers where they were going', () => {
    const result = runGuard('/account');

    expect(result).toBeInstanceOf(UrlTree);
    expect((result as UrlTree).toString()).toBe('/login?returnUrl=%2Faccount');
  });
});
