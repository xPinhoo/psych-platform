import { Component } from '@angular/core';

/** Admin area home. Story 2.6 adds the psychologist list and "Add psychologist" form here. */
@Component({
  selector: 'app-admin-home',
  template: `
    <h1>Clinic administration</h1>

    <section class="placeholder">
      <h2>Psychologists</h2>
      <p>Adding and managing psychologist accounts comes in story 2.6.</p>
    </section>
  `,
  styleUrl: '../areas.scss',
})
export class AdminHome {}
