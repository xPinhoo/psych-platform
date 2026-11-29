import { Component, OnInit, inject, signal } from '@angular/core';
import { Psychologist } from './psychologist.model';
import { PsychologistService } from './psychologist.service';

@Component({
  selector: 'app-psychologist-list',
  templateUrl: './psychologist-list.html',
  styleUrl: './psychologist-list.scss',
})
export class PsychologistList implements OnInit {
  private readonly service = inject(PsychologistService);

  protected readonly psychologists = signal<Psychologist[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.service.getAll().subscribe({
      next: (list) => {
        this.psychologists.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load the team. Is the backend running?');
        this.loading.set(false);
      },
    });
  }
}
