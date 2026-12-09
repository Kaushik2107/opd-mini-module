import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from './api.service';
import { Patient, Appointment } from './models';

// Manages the three small OPD screens.
@Component({ selector: 'app-root', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './app.component.html' })
export class AppComponent implements OnInit {
  screen = 'patients';
  authenticated = false;
  checkingSession = true;
  username = '';
  login = { username: '', password: '' };
  patients: Patient[] = [];
  allPatients: Patient[] = [];
  appointments: Appointment[] = [];
  history: Appointment[] = [];
  selected: Appointment | null = null;
  search = '';
  message = '';
  error = '';
  saving = false;
  date = this.today();
  historyPatientId = 0;
  patient = { name: '', gender: 'Male', age: null as number | null, phone: '' };
  booking = { patientId: 0, doctor: '', appointmentTime: '' };
  consultation = { temperature: null as number | null, pulse: null as number | null, notes: '' };

  // Receives the shared API service.
  constructor(private api: ApiService) {}
  // Checks for an existing login before loading any OPD data.
  ngOnInit() { this.checkSession(); }
  // Restores the session and refreshes Angular's CSRF cookie.
  checkSession() {
    this.checkingSession = true;
    this.api.session().subscribe({ next: session => {
      this.authenticated = session.authenticated; this.username = session.username;
      this.checkingSession = false; this.saving = false;
      if (this.authenticated) { this.loadPatients(); this.loadAllPatients(); this.loadAppointments(); }
    }, error: e => { this.checkingSession = false; this.fail(e); } });
  }
  // Signs in and clears the typed password immediately.
  signIn() {
    if (this.saving || this.checkingSession) return;
    this.saving = true; this.error = ''; this.message = '';
    this.api.signIn(this.login.username, this.login.password).subscribe({ next: () => {
      this.login.password = ''; this.message = 'Signed in successfully.'; this.checkSession();
    }, error: e => { this.login.password = ''; this.fail(e); } });
  }
  // Signs out and removes patient details from the screen.
  signOut() {
    if (this.saving) return;
    this.saving = true; this.error = '';
    this.api.signOut().subscribe({ next: () => {
      this.clearSession(); this.message = 'You have signed out.'; this.checkSession();
    }, error: e => this.fail(e) });
  }
  // Clears private data when the session ends.
  clearSession() {
    this.authenticated = false; this.username = ''; this.screen = 'patients'; this.saving = false;
    this.patients = []; this.allPatients = []; this.appointments = []; this.history = []; this.selected = null;
    this.search = ''; this.historyPatientId = 0; this.login = { username: '', password: '' };
    this.patient = { name: '', gender: 'Male', age: null, phone: '' };
    this.booking = { patientId: 0, doctor: '', appointmentTime: '' };
    this.consultation = { temperature: null, pulse: null, notes: '' };
  }
  // Builds today's date using local time.
  today() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }
  // Changes the visible screen.
  navigate(screen: string) { this.screen = screen; this.error = ''; this.message = ''; }
  // Shows an API error and unlocks the form.
  fail(error: HttpErrorResponse) {
    if (error.status === 401 && this.authenticated) {
      this.clearSession(); this.message = ''; this.checkSession();
    }
    this.error = error.error?.message || 'Cannot reach backend. Check that it is running.';
    this.saving = false;
  }
  // Refreshes the searchable patient table.
  loadPatients() { this.api.patients(this.search).subscribe({ next: rows => this.patients = rows, error: e => this.fail(e) }); }
  // Loads every patient for the dropdowns.
  loadAllPatients() { this.api.patients().subscribe({ next: rows => this.allPatients = rows, error: e => this.fail(e) }); }
  // Saves and resets the patient form.
  savePatient() {
    if (this.patient.age === null || this.saving) return;
    this.saving = true; this.error = ''; this.message = '';
    this.api.addPatient({ ...this.patient, age: this.patient.age }).subscribe({ next: () => {
      this.patient = { name: '', gender: 'Male', age: null, phone: '' };
      this.saving = false; this.message = 'Patient registered.'; this.loadPatients(); this.loadAllPatients();
    }, error: e => this.fail(e) });
  }
  // Refreshes appointments for the selected date.
  loadAppointments() { if (this.date) this.api.appointments(this.date).subscribe({ next: rows => this.appointments = rows, error: e => this.fail(e) }); }
  // Saves a booking and displays that day's visits.
  saveBooking() {
    if (this.saving) return;
    this.saving = true; this.error = ''; this.message = '';
    this.api.book(this.booking).subscribe({ next: row => {
      this.date = row.appointmentTime.slice(0, 10); this.saving = false; this.message = 'Appointment booked.';
      this.booking = { patientId: 0, doctor: '', appointmentTime: '' }; this.loadAppointments();
    }, error: e => this.fail(e) });
  }
  // Opens the consultation form for a booked visit.
  openConsultation(row: Appointment) {
    this.navigate('consultation'); this.selected = row;
    this.consultation = { temperature: null, pulse: null, notes: '' };
  }
  // Completes the selected visit and refreshes its history.
  saveConsultation() {
    if (!this.selected || this.consultation.temperature === null || this.consultation.pulse === null || this.saving) return;
    this.saving = true; this.error = ''; this.message = '';
    this.api.complete(this.selected.id, { ...this.consultation, temperature: this.consultation.temperature, pulse: this.consultation.pulse }).subscribe({ next: row => {
      this.saving = false; this.message = 'Consultation completed.'; this.selected = null;
      this.historyPatientId = row.patient.id; this.loadHistory(); this.loadAppointments();
    }, error: e => this.fail(e) });
  }
  // Loads the selected patient's completed visits.
  loadHistory() {
    this.history = [];
    if (this.historyPatientId) this.api.history(this.historyPatientId).subscribe({ next: rows => this.history = rows, error: e => this.fail(e) });
  }
}
