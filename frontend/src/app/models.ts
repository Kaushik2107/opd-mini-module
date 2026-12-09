// Describes the patient returned by the API.
export interface Patient { id: number; name: string; gender: string; age: number; phone: string; }
// Describes a doctor available in the booking dropdown.
export interface Doctor { id: number; name: string; }
// Describes the input for booking a visit.
export interface Booking { patientId: number; doctorId: number; appointmentTime: string; }
// Describes the input for moving a visit.
export interface Reschedule { doctorId: number; appointmentTime: string; }
// Describes a table page returned by the backend.
export interface PageResult<T> { content: T[]; page: number; totalPages: number; totalElements: number; }
// Describes the selected day's dashboard totals.
export interface Dashboard { total: number; booked: number; completed: number; cancelled: number; }
// Describes an appointment and its consultation summary.
export interface Appointment {
  id: number; patient: Patient; doctor: string; doctorId: number; appointmentTime: string; status: string;
  temperature: number | null; pulse: number | null; notes: string | null;
}
