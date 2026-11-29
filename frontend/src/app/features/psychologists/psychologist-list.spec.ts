import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PsychologistList } from './psychologist-list';

describe('PsychologistList', () => {
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [PsychologistList],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('renders one card per psychologist from the API', async () => {
    const fixture = TestBed.createComponent(PsychologistList);
    fixture.detectChanges();

    httpMock.expectOne('/api/v1/psychologists').flush([
      { id: 1, fullName: 'Ana Ribeiro', specialty: 'CBT', bio: null },
      { id: 2, fullName: 'Miguel Santos', specialty: 'Couples Therapy', bio: 'bio' },
    ]);
    await fixture.whenStable();

    const cards = (fixture.nativeElement as HTMLElement).querySelectorAll('.card');
    expect(cards.length).toBe(2);
    expect(cards[0].textContent).toContain('Ana Ribeiro');
  });

  it('shows an error message when the API fails', async () => {
    const fixture = TestBed.createComponent(PsychologistList);
    fixture.detectChanges();

    httpMock
      .expectOne('/api/v1/psychologists')
      .flush('boom', { status: 500, statusText: 'Server Error' });
    await fixture.whenStable();

    expect((fixture.nativeElement as HTMLElement).querySelector('.error')).toBeTruthy();
  });
});
