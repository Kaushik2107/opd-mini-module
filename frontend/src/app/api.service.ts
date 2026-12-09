import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Patient, Appointment, Doctor, Booking, Reschedule, PageResult, Dashboard } from './models';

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
  // Changes the staff password using the current authenticated session.
  changePassword(input: { currentPassword: string; newPassword: string }) { return this.http.post('/api/auth/password', input); }
  // Loads the dashboard counts for a day.
  dashboard(date: string) { return this.http.get<Dashboard>('/api/dashboard', { params: { date } }); }
  // Lists or searches patients.
  patients(search = '') { return this.http.get<Patient[]>('/api/patients', { params: { search } }); }
  // Loads one page for the patient table.
  patientPage(search: string, page: number) { return this.http.get<PageResult<Patient>>('/api/patients/page', { params: { search, page, size: 10 } }); }
  // Registers a patient.
  addPatient(patient: Omit<Patient, 'id'>) { return this.http.post<Patient>('/api/patients', patient); }
  // Saves changes to an existing patient.
  updatePatient(id: number, patient: Omit<Patient, 'id'>) { return this.http.put<Patient>(`/api/patients/${id}`, patient); }
  // Loads doctors for the booking and rescheduling dropdowns.
  doctors() { return this.http.get<Doctor[]>('/api/doctors'); }
  // Lists visits for a selected day.
  appointments(date: string) { return this.http.get<Appointment[]>('/api/appointments', { params: { date } }); }
  // Loads a page of appointments using the selected filters.
  appointmentPage(date: string, search: string, doctorId: number | null, status: string, page: number) {
    let params = new HttpParams().set('date', date).set('search', search).set('status', status).set('page', page).set('size', 10);
    if (doctorId !== null) params = params.set('doctorId', doctorId);
    return this.http.get<PageResult<Appointment>>('/api/appointments/page', { params });
  }
  // Books an appointment.
  book(request: Booking) { return this.http.post<Appointment>('/api/appointments', request); }
  // Changes a booked appointment's doctor or time.
  reschedule(id: number, request: Reschedule) { return this.http.put<Appointment>(`/api/appointments/${id}/reschedule`, request); }
  // Cancels a booked visit.
  cancel(id: number) { return this.http.put<Appointment>(`/api/appointments/${id}/cancel`, {}); }
  // Saves a consultation as completed.
  complete(id: number, request: { temperature: number; pulse: number; notes: string }) { return this.http.put<Appointment>(`/api/appointments/${id}/consultation`, request); }
  // Loads completed consultations for one patient.
  history(id: number) { return this.http.get<Appointment[]>(`/api/patients/${id}/consultations`); }
}
