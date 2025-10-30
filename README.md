# TripSync
ELEC5619_Practical03_Group_11

## Project Overview

**Problem:** Group travel planning is messy, details scatter across chats and docs, costs are hard to track, and no one knows the latest version of the itinerary.

**Solution:** A web app where groups co-author itineraries in real time, split costs transparently, and export a shared calendar to everyone’s device.

**Target users:** Friends, families, student groups, and small teams planning multi-day trips.

## Libraries and versions
- io.github.cdimascio:dotenv-java:2.3.2
- org.springframework.boot:spring-boot-starter-actuator
- org.springframework.boot:spring-boot-starter-data-jpa
- org.springframework.boot:spring-boot-starter-web
- org.springframework.security:spring-security-crypto
- io.jsonwebtoken:jjwt-api:0.11.5
- io.jsonwebtoken:jjwt-impl:0.11.5
- io.jsonwebtoken:jjwt-jackson:0.11.5
- org.projectlombok:lombok
- org.postgresql:postgresql
- org.springframework.boot:spring-boot-starter-test
- org.junit.platform:junit-platform-launcher

## Functional

* **Authenticate:** Sign up or sign in to the system.
* **Profile Editing:** Users can view and edit their corresponding profiles.
* **Create new trip:** A user can create a new trip, which will be the entry point for adding itineraries and expenses, and having an overview of the trip.
* **Real-time itinerary editor:** Day-by-day schedule; drag-and-drop activities; live presence & comments.
* **Add comments to trip:** Users can get trip feedback through comments.
* **Add new member:** New members can be added to the trip. The new member will be assigned to the editor role upon joining.
* **Cost splitting:** Add expenses, auto-calculate per-person shares (equal/percentage/custom), settle-up summaries.
* **Shared calendar export:** One-click iCal/Google/Outlook export; automatic timezone handling.
* **Mobile view:** Read & make edits on other devices.

## Non-functional

* **Single source of truth** for trip plans (≥90% of edits done in-app, not external docs).
* **Frictionless collaboration** (real-time latency < 300 ms for edits).
* **Low effort exports** (calendar export success > 95%; no manual fix-ups needed).
* **Privacy & security by default** Encrypt passwords in the database.

## Architecture at a Glance

* **Front-end (React):** React Frontend with state management and responsive UI.
* **Back-end (Spring Boot):** REST + WebSocket endpoints; Spring Security (JWT/OAuth2); role-based access; validation & rate-limiting.
* **Data layer:** SQL (Trips, ItineraryItems, Expenses, Users, Groups, Shares, Invitations, Notifications).

## How to run

Open two terminals, one for backend and one for frontend

### Backend

* Open a terminal
* Navigate to backend project folder `cd tripsync_backend`
* Create build folder `./gradlew build`
* Run TripsyncApplication.java
* Most of the time an error shows up after running TripsyncApplication.java. You will need to clean build the project using `./gradlew clean build`
* Re-run TripsyncApplication.java after performing clean build

### Frontend

* Open another terminal
* Navigate to frontend project folder `cd tripsync_frontend`
* Install dependencies (needed for first run and when dependencies change) `npm install`
* Start development server `npm start`
* If browser does not automatically open, open browser and go to `http://localhost:3000`

## Querying database
* Create new pgadmin server. Under 'Connection' tab, add following:
  * Host: aws-1-ap-southeast-2.pooler.supabase.com
  * Port: 5432
  * Maintenance DB: postgres
  * Username: postgres.zfoolafsgxjsfnabwrwo
  * Password: elec5619lab3group11
* Save and connect. Database and tables will be visible under `postgres/schemas/public/tables`
* E.g. query: `select * from public.users`

## Running tests
Run `./gradlew clean test jacocoTestReport` in `tripsync_backend`. Test coverage report will be in `tripsync_backend\build\jacocoHtml\index.html`, and test report will be in `tripsync_backend\build\reports\tests\test\index.html`.
