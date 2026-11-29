import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { fieldError } from '../../core/forms/field-error';
import { applyServerFieldErrors, asProblem } from '../../core/http/problem';
import { AdminPsychologist, AdminService } from './admin.service';

type Field = 'fullName' | 'specialty' | 'bio' | 'email' | 'password';

/** Admin area: the clinic's psychologists and a form to add new ones (with their login). */
@Component({
  selector: 'app-admin-home',
  imports: [ReactiveFormsModule],
  templateUrl: './admin-home.html',
  styleUrls: ['../areas.scss', './admin-home.scss'],
})
export class AdminHome implements OnInit {
  private readonly admin = inject(AdminService);

  protected readonly psychologists = signal<AdminPsychologist[]>([]);
  protected readonly loadError = signal(false);
  protected readonly submitting = signal(false);
  protected readonly serverError = signal<string | null>(null);
  protected readonly created = signal<string | null>(null);

  // Mirrors the backend's CreatePsychologistRequest rules.
  protected readonly form = inject(FormBuilder).nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(200)]],
    specialty: ['', [Validators.required, Validators.maxLength(200)]],
    bio: ['', Validators.maxLength(2000)],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(72)]],
  });

  ngOnInit(): void {
    this.load();
  }

  protected errorFor(field: Field): string | null {
    return fieldError(this.form.controls[field]);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.serverError.set(null);
    this.created.set(null);

    this.admin.createPsychologist(this.form.getRawValue()).subscribe({
      next: (p) => {
        this.submitting.set(false);
        this.created.set(`${p.fullName} was added and can now log in as ${p.email}.`);
        this.form.reset();
        this.load(); // re-read from the server rather than guessing the new list
      },
      error: (err: unknown) => {
        this.submitting.set(false);
        const problem = asProblem(err);
        if (problem?.status === 409) {
          const email = this.form.controls.email;
          email.setErrors({ server: problem.detail ?? 'Email already in use' });
          email.markAsTouched();
        } else if (!applyServerFieldErrors(this.form, problem)) {
          this.serverError.set('Could not add the psychologist. Please try again.');
        }
      },
    });
  }

  private load(): void {
    this.admin.listPsychologists().subscribe({
      next: (list) => {
        this.psychologists.set(list);
        this.loadError.set(false);
      },
      error: () => this.loadError.set(true),
    });
  }
}
