import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

interface Dashboard {
  psychologistId: number;
  fullName: string;
  specialty: string;
}

/** Psychologist area home. Calls the PSYCHOLOGIST-only endpoint from story 2.2. */
@Component({
  selector: 'app-psychologist-home',
  template: `
    @if (dashboard(); as d) {
      <h1>Welcome, {{ d.fullName }}</h1>
      <p class="muted">{{ d.specialty }}</p>
    } @else {
      <h1>Welcome</h1>
    }

    <section class="placeholder">
      <h2>Today's appointments</h2>
      <p>Your schedule will appear here (milestone 3).</p>
    </section>
  `,
  styleUrl: '../areas.scss',
})
export class PsychologistHome {
  protected readonly dashboard = toSignal(
    inject(HttpClient).get<Dashboard>('/api/v1/psychologist/dashboard'),
  );
}
