import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Psychologist } from './psychologist.model';

@Injectable({ providedIn: 'root' })
export class PsychologistService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/v1/psychologists';

  getAll(): Observable<Psychologist[]> {
    return this.http.get<Psychologist[]>(this.baseUrl);
  }

  getById(id: number): Observable<Psychologist> {
    return this.http.get<Psychologist>(`${this.baseUrl}/${id}`);
  }
}
