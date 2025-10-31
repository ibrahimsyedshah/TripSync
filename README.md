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

## Working Functionalities

**Authentication**

- The system allows users to sign up and log in using an email and password.

- Users can reset their password through a reset link (The link is sent to the development console)

**Real-Time Itinerary Editor**

- Users can create, view, and edit a day-by-day trip schedule.

- The itinerary displays a list of activities within and across trip days.

- Real-time updates are shown instantly when collaborators make changes.

- Users can add and view comments on itinerary items for team communication.

**Cost Splitting**

- Users can record trip-related expenses.

- The system automatically calculates per-person expense shares, supporting equal or custom splits.

- A settle-up summary is generated, showing who owes whom.

**Shared Calendar Export**

- Itinerary items can be exported to external calendars such as Google Calendar with one click.

**Invites and Roles**

- The system supports two roles: Trip Admin and Trip Editor.

- Members can invite other users to join a trip.

Role-based permissions are enforced:

- Only admins can delete trips.

- All members can edit trip components including itineraries, expenses, and comments.

- Editors can only leave a trip.

**Web View and User Interface**

- The system provides a web-optimized interface.

- A consistent navigation structure allows users to switch between Overview, Itinerary, Expenses, Calendar, and Comments without losing context.

- The interface is responsive and adapts to different devices (desktop, tablet, and mobile).

- Users edit activities or expenses inline with minimal clicks.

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
