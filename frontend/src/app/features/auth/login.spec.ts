import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { fakeJwt } from '../../../testing/fake-jwt';
import { Login } from './login';

describe('Login', () => {
  let httpMock: HttpTestingController;
  let navigateByUrl: ReturnType<typeof vi.spyOn>;

  function setup(returnUrl: string | null = null) {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { queryParamMap: convertToParamMap(returnUrl ? { returnUrl } : {}) } },
        },
      ],
    });
    httpMock = TestBed.inject(HttpTestingController);
    navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);

    const fixture = TestBed.createComponent(Login);
    fixture.detectChanges();
    return fixture;
  }

  function fillAndSubmit(fixture: ReturnType<typeof setup>, email: string, password: string) {
    const el = fixture.nativeElement as HTMLElement;
    const emailInput = el.querySelector<HTMLInputElement>('#email')!;
    const passwordInput = el.querySelector<HTMLInputElement>('#password')!;
    emailInput.value = email;
    emailInput.dispatchEvent(new Event('input'));
    passwordInput.value = password;
    passwordInput.dispatchEvent(new Event('input'));
    el.querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  afterEach(() => httpMock.verify());

  it('shows field errors and sends nothing when the form is invalid', () => {
    const fixture = setup();

    fillAndSubmit(fixture, 'not-an-email', '');

    httpMock.expectNone('/api/v1/auth/login');
    const errors = (fixture.nativeElement as HTMLElement).querySelectorAll('.field-error');
    expect(errors.length).toBe(2);
  });

  it('logs in and goes to the account page by default', () => {
    const fixture = setup();

    fillAndSubmit(fixture, 'ana@clinic.test', 'ana-dev-password');
    httpMock.expectOne('/api/v1/auth/login').flush({ accessToken: fakeJwt(), expiresAt: '' });

    expect(navigateByUrl).toHaveBeenCalledWith('/account');
  });

  it('goes back to the page the user originally wanted', () => {
    const fixture = setup('/account?tab=profile');

    fillAndSubmit(fixture, 'ana@clinic.test', 'ana-dev-password');
    httpMock.expectOne('/api/v1/auth/login').flush({ accessToken: fakeJwt(), expiresAt: '' });

    expect(navigateByUrl).toHaveBeenCalledWith('/account?tab=profile');
  });

  it('ignores a returnUrl pointing to another site (open redirect)', () => {
    const fixture = setup('//evil.example/phish');

    fillAndSubmit(fixture, 'ana@clinic.test', 'ana-dev-password');
    httpMock.expectOne('/api/v1/auth/login').flush({ accessToken: fakeJwt(), expiresAt: '' });

    expect(navigateByUrl).toHaveBeenCalledWith('/account');
  });

  it('shows a message when the credentials are wrong', () => {
    const fixture = setup();

    fillAndSubmit(fixture, 'ana@clinic.test', 'wrong-password');
    httpMock
      .expectOne('/api/v1/auth/login')
      .flush({ detail: 'Invalid email or password' }, { status: 401, statusText: 'Unauthorized' });
    fixture.detectChanges();

    const alert = (fixture.nativeElement as HTMLElement).querySelector('[role="alert"]');
    expect(alert?.textContent).toContain('Invalid email or password');
    expect(navigateByUrl).not.toHaveBeenCalled();
  });
});
