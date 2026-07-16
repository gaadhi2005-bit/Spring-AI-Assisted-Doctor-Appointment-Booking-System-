# DocBook — AI-Assisted Doctor Appointment Booking System

## Setup (do this first)

1. Open this folder in IntelliJ as a Maven project.
2. Create the database in MySQL:
   ```sql
   CREATE DATABASE docbook;
   ```
3. Set these as environment variables (don't put real values in
   `application.properties` — it's committed to git):
   - `DB_PASSWORD` → your MySQL root password
   - `GROQ_API_KEY` → get a free key at https://console.groq.com (API Keys → Create API Key)

   In IntelliJ: Run → Edit Configurations → Environment variables → add
   `DB_PASSWORD=yourpassword;GROQ_API_KEY=yourkey`.
   On the command line: `export DB_PASSWORD=yourpassword GROQ_API_KEY=yourkey`
   (Windows: `set DB_PASSWORD=yourpassword`).
4. Run `FirstprojectApplication.java`.
5. Open http://localhost:8080

## How doctor onboarding works now

Doctors manage their own profile — no admin needed:

1. Doctor registers at `/register` with role = **DOCTOR**.
2. On first login, since they have no Doctor profile yet, they're sent to
   `/doctor-setup` to pick their specialization (one-time).
3. They land on `/dashboard`, where a **"My Schedule"** section lets them
   add their own free time slots (date + time) whenever they want.
4. Patients booking through `/symptoms` → `/doctors` will now see any
   doctor who has added open slots.

If you want the old auto-seeded demo doctors instead (for quick testing
without registering doctors manually), set this in `application.properties`:
```properties
app.seed-demo-data=true
```
and restart — it creates 7 demo doctors (one per specialization) with open
slots, password `doctor123`, only on an empty database.

## What was fixed (the original "can't book appointment" bug)

1. **No doctor/slot data existed.** Originally the doctors/doctor_slots
   tables were empty with no way to populate them except manual SQL (which
   kept failing on foreign keys). → Fixed by giving doctors a self-service
   "My Schedule" page to add their own slots after login.

2. **The doctor dashboard looked up appointments by the wrong ID.** It
   queried by the `Doctor` table's id, but login only gives the `User` id.
   → Fixed via `findByDoctor_UserId` in `AppointmentRepository`.

Booking failures also used to fail *silently* (generic 500, no message).
Services/controllers now throw clear messages ("slot already booked",
"triage request not found", etc.) and the frontend displays them.

## Full test flow

1. Register a **DOCTOR** account at `/register` → login → set specialization
   at `/doctor-setup` → add a couple of free slots on the dashboard.
2. Register a **PATIENT** account → login → lands on `/symptoms`.
3. Type symptoms → **Analyze Symptoms** → see the AI triage card.
4. Click **Book Appointment** → pick the open slot you created → confirm.
5. Logout → log back in as the doctor → see the appointment with the AI
   summary on the dashboard → Accept/Reject.
