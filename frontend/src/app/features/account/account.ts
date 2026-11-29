import { HttpClient } from '@angular/common/http';
import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

interface Me {
  id: number;
  email: string;
  role: string;
}

/**
 * A protected page (behind authGuard). It calls GET /api/v1/auth/me, which only works if the
 * interceptor attached the token, so it's a live check that the whole chain works.
 * Story 2.5 replaces it with separate psychologist and patient areas.
 */
@Component({
  selector: 'app-account',
  template: `
    <h1>My account</h1>
    @if (me(); as me) {
      <dl>
        <dt>Email</dt>
        <dd>{{ me.email }}</dd>
        <dt>Role</dt>
        <dd>{{ me.role }}</dd>
      </dl>
    } @else {
      <p>Loading…</p>
    }
  `,
})
export class Account {
  protected readonly me = toSignal(inject(HttpClient).get<Me>('/api/v1/auth/me'));
}
