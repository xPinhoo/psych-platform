import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRouteSnapshot, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { fakeJwt } from '../../../testing/fake-jwt';
import { Role } from './auth.models';
import { roleGuard } from './role.guard';

describe('roleGuard', () => {
  function run(allowed: Role, url: string) {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient()] });
    return TestBed.runInInjectionContext(() =>
      roleGuard(allowed)({} as ActivatedRouteSnapshot, { url } as RouterStateSnapshot),
    );
  }

  beforeEach(() => localStorage.clear());

  it('lets the right role in', () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ role: 'PATIENT' }));

    expect(run('PATIENT', '/patient')).toBe(true);
  });

  it('sends a user with the wrong role to their own area', () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ role: 'PATIENT' }));

    const result = run('PSYCHOLOGIST', '/psychologist');

    expect((result as UrlTree).toString()).toBe('/patient');
  });

  it('sends logged-out users to /login with a returnUrl', () => {
    const result = run('ADMIN', '/admin');

    expect((result as UrlTree).toString()).toBe('/login?returnUrl=%2Fadmin');
  });
});
