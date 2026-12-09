import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm, NgModel } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService } from './api.service';
import { Patient, Appointment, Doctor } from './models';

// Manages the three small OPD screens.
@Component({ selector: 'app-root', standalone: true, imports: [CommonModule, FormsModule], templateUrl: './app.component.html' })
export class AppComponent implements OnInit {
  screen = 'dashboard';
  dashboardDate = this.today();
  dashboard = { total: 0, booked: 0, completed: 0, cancelled: 0 };
  patientPage = 0;
  patientPages = 0;
  patientCount = 0;
  appointmentPage = 0;
  appointmentPages = 0;
  appointmentCount = 0;
  appointmentSearch = '';
  doctorFilter: number | null = null;
  statusFilter = '';
  password = { currentPassword: '', newPassword: '', confirmPassword: '' };
  printSummary: Appointment | null = null;
  authenticated = false;
  checkingSession = true;
  username = '';
  login = { username: '', password: '' };
  patients: Patient[] = [];
  allPatients: Patient[] = [];
  appointments: Appointment[] = [];
  doctors: Doctor[] = [];
  editingPatientId: number | null = null;
  reschedulingId: number | null = null;
  cancelling: Appointment | null = null;
  fieldErrors: Record<string, string> = {};
  history: Appointment[] = [];
  selected: Appointment | null = null;
  search = '';
  message = '';
  error = '';
  saving = false;
  date = this.today();
  historyPatientId = 0;
  patient = { name: '', gender: 'Male', age: null as number | null, phone: '' };
  booking = { patientId: null as number | null, doctorId: null as number | null, appointmentTime: '' };
  rescheduling = { doctorId: null as number | null, appointmentTime: '' };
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
      if (this.authenticated) { this.loadPatients(); this.loadAllPatients(); this.loadAppointments(); this.loadDoctors(); }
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
    this.authenticated = false; this.username = ''; this.screen = 'dashboard'; this.saving = false;
    this.patients = []; this.allPatients = []; this.appointments = []; this.history = []; this.selected = null;
    this.search = ''; this.historyPatientId = 0; this.login = { username: '', password: '' };
    this.patient = { name: '', gender: 'Male', age: null, phone: '' };
    this.booking = { patientId: null, doctorId: null, appointmentTime: '' };
    this.doctors = []; this.editingPatientId = null; this.reschedulingId = null; this.cancelling = null;
    this.rescheduling = { doctorId: null, appointmentTime: '' }; this.fieldErrors = {};
    this.password = { currentPassword: '', newPassword: '', confirmPassword: '' }; this.printSummary = null;
    this.patientPage = 0; this.patientPages = 0; this.patientCount = 0;
    this.appointmentPage = 0; this.appointmentPages = 0; this.appointmentCount = 0;
    this.appointmentSearch = ''; this.doctorFilter = null; this.statusFilter = '';
    this.dashboard = { total: 0, booked: 0, completed: 0, cancelled: 0 };
    this.consultation = { temperature: null, pulse: null, notes: '' };
  }
  // Builds today's date using local time.
  today() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }
  // Changes the visible screen.
  navigate(screen: string) {
    this.screen = screen; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.printSummary = null;
    this.password = { currentPassword: '', newPassword: '', confirmPassword: '' };
    if (screen === 'dashboard') this.loadDashboard();
  }
  // Shows an API error and unlocks the form.
  fail(error: HttpErrorResponse) {
    if (error.status === 401 && this.authenticated) {
      this.clearSession(); this.message = ''; this.checkSession();
    }
    this.error = error.error?.message || 'Cannot reach backend. Check that it is running.';
    this.fieldErrors = error.error?.errors || {};
    this.saving = false;
  }
  // Refreshes the searchable patient table.
  loadPatients(reset = false) {
    if (reset) this.patientPage = 0;
    this.api.patientPage(this.search, this.patientPage).subscribe({ next: result => {
      this.patients = result.content; this.patientPages = result.totalPages; this.patientCount = result.totalElements;
      if (this.patientPage > 0 && this.patientPage >= result.totalPages) { this.patientPage = Math.max(0, result.totalPages - 1); this.loadPatients(); }
    }, error: e => this.fail(e) });
  }
  // Loads every patient for the dropdowns.
  loadAllPatients() { this.api.patients().subscribe({ next: rows => this.allPatients = rows, error: e => this.fail(e) }); }
  // Refreshes the doctor dropdown.
  loadDoctors() { this.api.doctors().subscribe({ next: rows => this.doctors = rows, error: e => this.fail(e) }); }
  // Explains an invalid field after it is touched or submitted.
  fieldError(field: string, control: NgModel) {
    if (this.fieldErrors[field]) return this.fieldErrors[field];
    if (!control.touched || !control.errors) return '';
    const errors = control.errors;
    if (errors['required']) return 'This field is required.';
    if (errors['min']) return `Enter ${errors['min'].min} or more.`;
    if (errors['max']) return `Enter ${errors['max'].max} or less.`;
    if (errors['pattern']) return field === 'phone' ? 'Enter a 10-digit phone number.' : (field === 'age' || field === 'pulse' ? 'Enter a whole number.' : 'Enter text, not only spaces.');
    if (errors['minlength']) return `Use at least ${errors['minlength'].requiredLength} characters.`;
    return 'Check this value.';
  }
  // Loads patient details into the registration form for editing.
  editPatient(row: Patient, form: NgForm) {
    this.editingPatientId = row.id; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.patient = { name: row.name, gender: row.gender, age: row.age, phone: row.phone };
    form.resetForm(this.patient);
  }
  // Returns the patient form to registration mode.
  resetPatient(form: NgForm) {
    this.editingPatientId = null; this.fieldErrors = {};
    this.patient = { name: '', gender: 'Male', age: null, phone: '' };
    form.resetForm(this.patient);
  }
  // Saves and resets the patient form.
  savePatient(form: NgForm) {
    form.form.markAllAsTouched();
    if (form.invalid || this.patient.age === null || this.saving) return;
    this.saving = true; this.error = ''; this.message = ''; this.fieldErrors = {};
    const editing = this.editingPatientId;
    const input = { ...this.patient, age: this.patient.age };
    const request = editing ? this.api.updatePatient(editing, input) : this.api.addPatient(input);
    request.subscribe({ next: () => {
      this.resetPatient(form);
      this.saving = false; this.message = editing ? 'Patient details updated.' : 'Patient registered.';
      this.loadPatients(); this.loadAllPatients(); this.loadAppointments(); this.loadHistory();
    }, error: e => this.fail(e) });
  }
  // Refreshes appointments for the selected date.
  loadAppointments(reset = false) {
    if (reset) this.appointmentPage = 0;
    this.loadDashboard();
    if (this.date) this.api.appointmentPage(this.date, this.appointmentSearch, this.doctorFilter, this.statusFilter, this.appointmentPage).subscribe({ next: result => {
      this.appointments = result.content; this.appointmentPages = result.totalPages; this.appointmentCount = result.totalElements;
      if (this.appointmentPage > 0 && this.appointmentPage >= result.totalPages) { this.appointmentPage = Math.max(0, result.totalPages - 1); this.loadAppointments(); }
    }, error: e => this.fail(e) });
  }
  // Refreshes the dashboard using its selected date.
  loadDashboard() { if (this.dashboardDate) this.api.dashboard(this.dashboardDate).subscribe({ next: data => this.dashboard = data, error: e => this.fail(e) }); }
  // Clears the appointment filters and starts from the first page.
  clearAppointmentFilters() { this.appointmentSearch = ''; this.doctorFilter = null; this.statusFilter = ''; this.loadAppointments(true); }
  // Opens a printable consultation sheet using the saved record.
  printConsultation(row: Appointment) { this.printSummary = row; setTimeout(() => window.print(), 0); }
  // Verifies the form before changing the password and signing out.
  changePassword(form: NgForm) {
    form.form.markAllAsTouched();
    if (form.invalid || this.password.newPassword !== this.password.confirmPassword || this.saving) return;
    this.saving = true; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.api.changePassword({ currentPassword: this.password.currentPassword, newPassword: this.password.newPassword }).subscribe({ next: () => {
      this.clearSession(); this.message = 'Password changed. Please sign in again.'; this.checkSession();
    }, error: e => { this.password.currentPassword = ''; this.fail(e); } });
  }
  // Saves a booking and displays that day's visits.
  saveBooking(form: NgForm) {
    form.form.markAllAsTouched();
    if (form.invalid || !this.booking.patientId || !this.booking.doctorId || this.saving) return;
    this.saving = true; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.api.book({ ...this.booking, patientId: this.booking.patientId, doctorId: this.booking.doctorId }).subscribe({ next: row => {
      this.date = row.appointmentTime.slice(0, 10); this.saving = false; this.message = 'Appointment booked.';
      this.booking = { patientId: null, doctorId: null, appointmentTime: '' }; form.resetForm(this.booking); this.loadAppointments();
    }, error: e => this.fail(e) });
  }
  // Opens the small rescheduling form below the booking form.
  openReschedule(row: Appointment) {
    this.reschedulingId = row.id; this.cancelling = null; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.rescheduling = { doctorId: row.doctorId, appointmentTime: row.appointmentTime.slice(0, 16) };
  }
  // Saves a changed doctor or appointment time.
  saveReschedule(form: NgForm) {
    form.form.markAllAsTouched();
    if (form.invalid || !this.reschedulingId || !this.rescheduling.doctorId || this.saving) return;
    this.saving = true; this.error = ''; this.message = ''; this.fieldErrors = {};
    this.api.reschedule(this.reschedulingId, { ...this.rescheduling, doctorId: this.rescheduling.doctorId }).subscribe({ next: row => {
      this.date = row.appointmentTime.slice(0, 10); this.reschedulingId = null; this.saving = false;
      this.message = 'Appointment rescheduled.'; this.loadAppointments();
    }, error: e => this.fail(e) });
  }
  // Shows an inline confirmation before cancellation.
  askCancel(row: Appointment) { this.cancelling = row; this.reschedulingId = null; this.error = ''; this.message = ''; this.fieldErrors = {}; }
  // Cancels the appointment selected in the confirmation box.
  cancelAppointment() {
    if (!this.cancelling || this.saving) return;
    this.saving = true; this.error = '';
    this.api.cancel(this.cancelling.id).subscribe({ next: () => {
      this.cancelling = null; this.saving = false; this.message = 'Appointment cancelled.'; this.loadAppointments();
    }, error: e => this.fail(e) });
  }
  // Opens the consultation form for a booked visit.
  openConsultation(row: Appointment) {
    this.navigate('consultation'); this.selected = row;
    this.consultation = { temperature: null, pulse: null, notes: '' };
  }
  // Completes the selected visit and refreshes its history.
  saveConsultation(form: NgForm) {
    form.form.markAllAsTouched();
    if (form.invalid || !this.selected || this.consultation.temperature === null || this.consultation.pulse === null || this.saving) return;
    this.saving = true; this.error = ''; this.message = ''; this.fieldErrors = {};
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
