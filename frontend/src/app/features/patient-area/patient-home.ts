import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

/** Patient area home. */
@Component({
  selector: 'app-patient-home',
  imports: [RouterLink],
  template: `
    <h1>Welcome</h1>
    <p class="muted">Logged in as {{ auth.currentUser()?.email }}</p>

    <section class="placeholder">
      <h2>Your appointments</h2>
      <p>Upcoming sessions and booking will appear here (milestones 3 and 5).</p>
      <p>Meanwhile, <a routerLink="/">meet our team</a>.</p>
    </section>
  `,
  styleUrl: '../areas.scss',
})
export class PatientHome {
  protected readonly auth = inject(AuthService);
}
