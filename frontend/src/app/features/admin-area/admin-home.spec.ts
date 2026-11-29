import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AdminHome } from './admin-home';

const URL = '/api/v1/admin/psychologists';

describe('AdminHome', () => {
  let httpMock: HttpTestingController;

  function setup() {
    TestBed.configureTestingModule({
      imports: [AdminHome],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    httpMock = TestBed.inject(HttpTestingController);
    const fixture = TestBed.createComponent(AdminHome);
    fixture.detectChanges();
    httpMock.expectOne(URL).flush([
      { id: 1, fullName: 'Ana Ribeiro', specialty: 'CBT', email: 'ana@clinic.test' },
      { id: 2, fullName: 'Miguel Santos', specialty: 'Couples Therapy', email: null },
    ]);
    fixture.detectChanges();
    return fixture;
  }

  const el = (f: ReturnType<typeof setup>) => f.nativeElement as HTMLElement;

  function fillAndSubmit(fixture: ReturnType<typeof setup>, values: Record<string, string>) {
    for (const [id, value] of Object.entries(values)) {
      const input = el(fixture).querySelector<HTMLInputElement | HTMLTextAreaElement>(`#${id}`)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    }
    el(fixture).querySelector('form')!.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  const valid = {
    fullName: 'Tiago Moreira',
    specialty: 'Trauma and PTSD',
    bio: '',
    email: 'tiago@clinic.test',
    password: 'tiago-dev-password',
  };

  afterEach(() => httpMock.verify());

  it('lists psychologists and marks the ones without a login', () => {
    const rows = el(setup()).querySelectorAll('tbody tr');

    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('ana@clinic.test');
    expect(rows[1].textContent).toContain('No login yet');
  });

  it('does not send an invalid form', () => {
    const fixture = setup();

    fillAndSubmit(fixture, { fullName: '', specialty: '', email: 'nope', password: 'short' });

    httpMock.expectNone({ method: 'POST', url: URL });
    expect(el(fixture).querySelectorAll('.field-error').length).toBe(4);
  });

  it('creates the psychologist, confirms it and reloads the list', () => {
    const fixture = setup();

    fillAndSubmit(fixture, valid);
    const post = httpMock.expectOne({ method: 'POST', url: URL });
    expect(post.request.body).toEqual(valid);
    post.flush({ id: 4, fullName: 'Tiago Moreira', specialty: 'Trauma and PTSD', email: 'tiago@clinic.test' });

    httpMock.expectOne({ method: 'GET', url: URL }).flush([]); // the reload
    fixture.detectChanges();

    expect(el(fixture).querySelector('[role="status"]')?.textContent).toContain('Tiago Moreira was added');
    expect(el(fixture).querySelector<HTMLInputElement>('#fullName')!.value).toBe(''); // form was reset
  });

  it('shows "email taken" under the email field on 409', () => {
    const fixture = setup();

    fillAndSubmit(fixture, valid);
    httpMock
      .expectOne({ method: 'POST', url: URL })
      .flush(
        { status: 409, title: 'Conflict', detail: 'An account with this email already exists' },
        { status: 409, statusText: 'Conflict' },
      );
    fixture.detectChanges();

    expect(el(fixture).querySelector('.field-error')?.textContent).toContain('already exists');
  });
});
