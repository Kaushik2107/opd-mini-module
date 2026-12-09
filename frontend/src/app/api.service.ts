import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Patient, Appointment } from './models';

// Keeps backend calls in one place.
@Injectable({ providedIn: 'root' })
export class ApiService {
  // Receives Angular's HTTP client.
  constructor(private http: HttpClient) {}
  // Checks the login session and refreshes the CSRF cookie.
  session() { return this.http.get<{ authenticated: boolean; username: string }>('/api/auth/session'); }
  // Sends credentials to Spring Security's login endpoint.
  signIn(username: string, password: string) {
    const body = new HttpParams().set('username', username).set('password', password);
    return this.http.post('/api/auth/login', body);
  }
  // Ends the server session.
  signOut() { return this.http.post('/api/auth/logout', {}); }
  // Lists or searches patients.
  patients(search = '') { return this.http.get<Patient[]>('/api/patients', { params: { search } }); }
  // Registers a patient.
  addPatient(patient: Omit<Patient, 'id'>) { return this.http.post<Patient>('/api/patients', patient); }
  // Lists visits for a selected day.
  appointments(date: string) { return this.http.get<Appointment[]>('/api/appointments', { params: { date } }); }
  // Books an appointment.
  book(request: { patientId: number; doctor: string; appointmentTime: string }) { return this.http.post<Appointment>('/api/appointments', request); }
  // Saves a consultation as completed.
  complete(id: number, request: { temperature: number; pulse: number; notes: string }) { return this.http.put<Appointment>(`/api/appointments/${id}/consultation`, request); }
  // Loads completed consultations for one patient.
  history(id: number) { return this.http.get<Appointment[]>(`/api/patients/${id}/consultations`); }
}
