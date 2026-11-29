import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { fakeJwt } from '../testing/fake-jwt';
import { App } from './app';

describe('App', () => {
  function render() {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient()],
    });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  beforeEach(() => localStorage.clear());

  it('renders the brand in the header', () => {
    expect(render().querySelector('.brand')?.textContent).toContain('Psych Platform');
  });

  it('shows "Register" and "Log in" links when logged out', () => {
    const nav = render().querySelector('.user-nav')?.textContent;
    expect(nav).toContain('Register');
    expect(nav).toContain('Log in');
  });

  it('shows the user email and "Log out" when logged in', () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ email: 'ana@clinic.test' }));

    const nav = render().querySelector('.user-nav')?.textContent;

    expect(nav).toContain('ana@clinic.test');
    expect(nav).toContain('Log out');
  });

  it("links the user's email to their own area", () => {
    localStorage.setItem('psych.accessToken', fakeJwt({ role: 'PATIENT' }));

    expect(render().querySelector('.user-email')?.getAttribute('href')).toBe('/patient');
  });
});
