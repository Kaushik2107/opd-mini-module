// Describes the patient returned by the API.
export interface Patient { id: number; name: string; gender: string; age: number; phone: string; }
// Describes an appointment and its consultation summary.
export interface Appointment {
  id: number; patient: Patient; doctor: string; appointmentTime: string; status: string;
  temperature: number | null; pulse: number | null; notes: string | null;
}
