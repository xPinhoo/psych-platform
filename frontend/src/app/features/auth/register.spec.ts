import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { fakeJwt } from '../../../testing/fake-jwt';
import { Register } from './register';

describe('Register', () => {
  let httpMock: HttpTestingController;
  let navigateByUrl: ReturnType<typeof vi.spyOn>;

  function setup() {
    localStorage.clear();
    TestBed.configureTestingModule({
      imports: [Register],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    httpMock = TestBed.inject(HttpTestingController);
    navigateByUrl = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
    const fixture = TestBed.createComponent(Register);
    fixture.detectChanges();
    return fixture;
  }

  function fillAndSubmit(fixture: ReturnType<typeof setup>, values: Record<string, string>) {
    const el = fixture.nativeElement as HTMLElement;
    for (const [id, value] of Object.entries(values)) {
      const input = el.querySelector<HTMLInputElement>(`#${id}`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    el.querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  const fieldErrors = (fixture: ReturnType<typeof setup>) =>
    [...(fixture.nativeElement as HTMLElement).querySelectorAll('.field-error')].map((e) =>
      e.textContent!.trim(),
    );

  const valid = { fullName: 'Rita Costa', email: 'rita@clinic.test', password: 'a-long-password' };

  afterEach(() => httpMock.verify());

  it('validates on the client and sends nothing when invalid', () => {
    const fixture = setup();

    fillAndSubmit(fixture, { fullName: '', email: 'nope', password: 'short' });

    httpMock.expectNone('/api/v1/auth/register');
    expect(fieldErrors(fixture)).toEqual([
      'This field is required.',
      'Enter a valid email.',
      'Use at least 10 characters.',
    ]);
  });

  it('registers and goes to the patient area', () => {
    const fixture = setup();

    fillAndSubmit(fixture, valid);
    const req = httpMock.expectOne('/api/v1/auth/register');
    expect(req.request.body).toEqual(valid);
    req.flush({ accessToken: fakeJwt({ role: 'PATIENT' }), expiresAt: '' }, { status: 201, statusText: 'Created' });

    expect(navigateByUrl).toHaveBeenCalledWith('/patient');
  });

  it('shows "email taken" under the email field on 409', () => {
    const fixture = setup();

    fillAndSubmit(fixture, valid);
    httpMock.expectOne('/api/v1/auth/register').flush(
      { status: 409, title: 'Conflict', detail: 'An account with this email already exists' },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(fieldErrors(fixture)).toEqual(['An account with this email already exists']);
    expect(navigateByUrl).not.toHaveBeenCalled();
  });

  it('shows the server field errors from a 400 under the right inputs', () => {
    const fixture = setup();

    fillAndSubmit(fixture, valid);
    httpMock.expectOne('/api/v1/auth/register').flush(
      { status: 400, title: 'Bad Request', errors: { password: 'too common' } },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(fieldErrors(fixture)).toEqual(['too common']);
  });
});
