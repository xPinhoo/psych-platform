import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

/** Mirrors the backend's AdminPsychologistResponse. email is null if the psychologist has no login. */
export interface AdminPsychologist {
  id: number;
  fullName: string;
  specialty: string;
  email: string | null;
}

export interface CreatePsychologist {
  fullName: string;
  specialty: string;
  bio: string;
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/v1/admin/psychologists';

  listPsychologists(): Observable<AdminPsychologist[]> {
    return this.http.get<AdminPsychologist[]>(this.url);
  }

  createPsychologist(body: CreatePsychologist): Observable<AdminPsychologist> {
    return this.http.post<AdminPsychologist>(this.url, body);
  }
}
