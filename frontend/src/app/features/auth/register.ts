import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { homeFor } from '../../core/auth/role-home';
import { applyServerFieldErrors, asProblem } from '../../core/http/problem';

/** Public sign-up for new patients. Psychologists are created by the clinic admin (story 2.6). */
@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './login.scss',
})
export class Register {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  // Same rules as the backend's RegisterRequest, so most mistakes are caught before a round trip.
  // The backend still validates everything: client-side checks are for convenience only.
  protected readonly form = inject(FormBuilder).nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(200)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(72)]],
  });

  protected readonly submitting = signal(false);
  protected readonly serverError = signal<string | null>(null);

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.serverError.set(null);

    const { fullName, email, password } = this.form.getRawValue();
    this.auth.register(fullName, email, password).subscribe({
      next: (user) => this.router.navigateByUrl(homeFor(user.role)),
      error: (err: unknown) => {
        this.submitting.set(false);
        const problem = asProblem(err);

        if (problem?.status === 409) {
          const email = this.form.controls.email;
          email.setErrors({ server: problem.detail ?? 'Email already in use' });
          email.markAsTouched(); // errors only show on touched fields

        } else if (!applyServerFieldErrors(this.form, problem)) {
          this.serverError.set('Something went wrong. Please try again.');
        }
      },
    });
  }

  /** One message per field: the first failing rule wins. */
  protected errorFor(field: 'fullName' | 'email' | 'password'): string | null {
    const c = this.form.controls[field];
    if (!c.touched || !c.errors) {
      return null;
    }
    if (c.errors['server']) return c.errors['server'];
    if (c.errors['required']) return 'This field is required.';
    if (c.errors['email']) return 'Enter a valid email.';
    if (c.errors['minlength']) return 'Use at least 10 characters.';
    if (c.errors['maxlength']) return 'This is too long.';
    return 'Invalid value.';
  }
}
