/** Mirrors the backend's PsychologistResponse DTO. */
export interface Psychologist {
  id: number;
  fullName: string;
  specialty: string;
  bio: string | null;
}
