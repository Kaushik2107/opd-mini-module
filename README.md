# OPD Mini Module

A small application for registering patients, booking appointments and saving consultation summaries. Built with Spring Boot, Maven, Angular and MySQL.

## Sign in

Use this account for the local demo:

- Username: `admin`
- Password: `Admin@123`

Sign-in is required to view or change OPD records. Use **Sign out** when finished. Refreshing the page keeps you signed in while the server session is active. Sessions expire after 30 minutes of inactivity; restarting the backend also signs you out.

Passwords are saved as BCrypt hashes. The application uses server-side sessions and CSRF protection, without storing passwords or login tokens in browser storage.

## Requirements

- Java 17 or newer
- Maven 3.6.3 or newer
- Node.js 24.x and npm
- MySQL 8 for the MySQL setup below

Check the installed tools:

```powershell
java -version
mvn -version
node -v
npm.cmd -v
```

The commands below assume the project is in `D:\Task\opd-project`. Change the path if you extracted it somewhere else.

## Run the backend

For a quick local run without MySQL:

```powershell
cd D:\Task\opd-project\backend
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Wait for `Started OpdApplication`. The backend runs on port 8080. This demo mode uses H2 and saves records in `backend/data`, so the data remains after a restart.

If Maven is not installed, the ZIP also includes a built JAR. Run it from the backend folder instead:

```powershell
cd D:\Task\opd-project\backend
java -jar target/opd-1.0.0.jar --spring.profiles.active=demo
```

Java 17 or newer is still required. Rebuild the JAR with `mvn package` after changing Java code.

## Run the frontend

Keep the backend running and open a second terminal:

```powershell
cd D:\Task\opd-project\frontend
npm.cmd install
npm.cmd start
```

Run `npm.cmd install` the first time, or after changing dependencies.

Open **http://localhost:4200**. Keep both terminals open while using the application. Press `Ctrl+C` in each terminal to stop it.



To choose your own first account, set these variables before starting the backend for the first time:

```powershell
$env:OPD_USERNAME="staff"
$env:OPD_PASSWORD="ChooseYourOwnPassword123!"
```

The account is created only when the `app_users` table is empty. Changing these variables later does not overwrite an existing account. H2 and MySQL each create their own first account. There is no public signup or password-reset screen in this small project.

## Try the application

1. Sign in, then open **Patients** and register a patient. Use a 10-digit phone number.
2. Search for the patient by name or phone. Use **Edit** to correct their details, then **Save patient**.
3. Open **Appointments**, select the patient and choose a doctor from the dropdown. Choose today and a time a few minutes ahead, then book the appointment.
4. Click **Consult** beside the appointment. Enter temperature, pulse and notes, then click **Complete consultation**.
5. Check the patient's completed consultation history. The appointment should now show `COMPLETED`.
6. Sign out. The OPD screens should disappear. Try an incorrect password to check the sign-in error, then sign in again.

The **Dashboard** shows total, booked, completed and cancelled appointments for its selected date. In **Appointments**, combine patient name/phone, doctor and status filters. Patient and appointment tables show 10 records per page with Previous/Next controls.

Completed visits have a **Print summary** button in the consultation history. It opens the browser print dialog with a clean summary; choose a printer or Save as PDF. Only the selected saved consultation is printed.

Use **Account** to change your password. Enter the current password, a different new password of at least 8 characters, and matching confirmation. A successful change signs this browser out. Other browser sessions are not automatically revoked in this small project.

The appointment list shows today by default. Use the date field to view another day. Past bookings are rejected, and appointments on a future day cannot be completed.

Use **Reschedule** to change the doctor or time of a booked visit. Use **Cancel** and confirm to mark it CANCELLED. Completed and cancelled appointments cannot be changed. Cancelling a visit makes its doctor/time slot available again.

A doctor can have only one non-cancelled appointment in the same minute. The backend checks and locks doctor bookings inside a transaction, including simultaneous requests. These are minute-based booking slots, not an appointment-duration or working-hours system. Errors appear beside invalid form fields and booking conflicts appear above the form.

On the first updated startup, the application creates the doctor table and adds three sample doctors. Existing appointments are linked to matching doctor records; other existing doctor names are added to the dropdown. Patient records and consultation notes are preserved. Duplicate appointments already saved before this update are not automatically deleted.

## Updated API inputs

Bookings now accept `patientId`, `doctorId` and `appointmentTime`; the doctor ID comes from `GET /api/doctors`. The appointment response still includes the readable `doctor` name and now also includes `doctorId`.

- `PUT /api/patients/{id}` updates name, gender, age and phone.
- `PUT /api/appointments/{id}/reschedule` accepts `doctorId` and `appointmentTime`.
- `PUT /api/appointments/{id}/cancel` cancels a booked visit.
- `GET /api/patients/page?search=text&page=0&size=10` returns a patient page.
- `GET /api/appointments/page` accepts `date`, `search`, `doctorId`, `status`, `page` and `size` filters.
- `GET /api/dashboard?date=YYYY-MM-DD` returns the day's appointment totals.
- `POST /api/auth/password` accepts `currentPassword` and `newPassword` and ends the current session.

All these URLs require a staff session. Write requests also require the CSRF header supplied by the Angular app.

The workflow update has 13 passing backend integration tests. Tests cover booking collisions (including concurrent requests), legacy doctor migration, patient edits, visit changes, paginated searches, dashboard totals and password replacement. The test accounts and database are separate from your saved demo data.

## Tests and build

Backend tests and JAR:

```powershell
cd D:\Task\opd-project\backend
mvn test
mvn package
```

Frontend build:

```powershell
cd D:\Task\opd-project\frontend
npm.cmd run build
```

The JAR is generated at `backend/target/opd-1.0.0.jar`. After building, you can also start the demo backend with:

```powershell
java -jar target/opd-1.0.0.jar --spring.profiles.active=demo
```

Run that command from the `backend` folder. Stop the running backend before rebuilding its JAR on Windows.
