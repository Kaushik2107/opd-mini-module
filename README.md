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
2. Search for the patient by name or phone.
3. Open **Appointments**, select the patient and enter a doctor's name. Choose today and a time a few minutes ahead, then book the appointment.
4. Click **Consult** beside the appointment. Enter temperature, pulse and notes, then click **Complete consultation**.
5. Check the patient's completed consultation history. The appointment should now show `COMPLETED`.
6. Sign out. The OPD screens should disappear. Try an incorrect password to check the sign-in error, then sign in again.

The appointment list shows today by default. Use the date field to view another day. Past bookings are rejected, and appointments on a future day cannot be completed.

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
