import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';

/** Shape of the backend's problem+json error responses (RFC 9457). */
export interface Problem {
  status: number;
  title: string;
  detail?: string;
  /** Present on 400 validation errors: field name → message. */
  errors?: Record<string, string>;
}

export function asProblem(err: unknown): Problem | null {
  return err instanceof HttpErrorResponse && err.error && typeof err.error === 'object'
    ? (err.error as Problem)
    : null;
}

/**
 * Puts the server's per-field messages onto the matching form controls as a "server" error,
 * so they show up under the right input just like client-side validation messages.
 * Returns true if at least one field error was applied.
 */
export function applyServerFieldErrors(form: FormGroup, problem: Problem | null): boolean {
  let applied = false;
  for (const [field, message] of Object.entries(problem?.errors ?? {})) {
    const control = form.get(field);
    if (control) {
      control.setErrors({ server: message });
      control.markAsTouched();
      applied = true;
    }
  }
  return applied;
}
