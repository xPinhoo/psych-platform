import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth/auth.service';
import { homeFor } from './core/auth/role-home';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Link to the logged-in user's own area, e.g. /patient. */
  protected readonly myArea = computed(() => {
    const user = this.auth.currentUser();
    return user ? homeFor(user.role) : '/';
  });

  logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/');
  }
}
