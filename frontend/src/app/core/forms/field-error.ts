import { AbstractControl } from '@angular/forms';

/**
 * The message to show under an input, or null. One message per field: the first failing rule
 * wins. Only shown once the user has touched the field (or tried to submit), so a fresh form
 * isn't covered in red. A "server" error comes from the API (see core/http/problem.ts).
 */
export function fieldError(control: AbstractControl): string | null {
  const errors = control.errors;
  if (!control.touched || !errors) {
    return null;
  }
  if (errors['server']) return errors['server'];
  if (errors['required']) return 'This field is required.';
  if (errors['email']) return 'Enter a valid email.';
  if (errors['minlength']) return `Use at least ${errors['minlength'].requiredLength} characters.`;
  if (errors['maxlength']) return `Use at most ${errors['maxlength'].requiredLength} characters.`;
  return 'Invalid value.';
}
