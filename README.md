# TripSync
ELEC5619_Practical03_Group_11

## Project Overview

**Problem:** Group travel planning is messy, details scatter across chats and docs, costs are hard to track, and no one knows the latest version of the itinerary.

**Solution:** A web app where groups co-author itineraries in real time, split costs transparently, and export a shared calendar to everyone’s device.

**Target users:** Friends, families, student groups, and small teams planning multi-day trips.

## Core Features

* **Real-time itinerary editor:** Day-by-day schedule; drag-and-drop activities; live presence & comments.
* **Cost splitting:** Add expenses, auto-calculate per-person shares (equal/percentage/custom), settle-up summaries.
* **Shared calendar export:** One-click iCal/Google/Outlook export; automatic timezone handling.
* **Invites & roles:** Owner, Editor, Viewer permissions; link or email invites.
* **Mobile view:** Read & make edits on other devices.

## High-Level Goals & Success Metrics

* **Single source of truth** for trip plans (≥90% of edits done in-app, not external docs).
* **Frictionless collaboration** (real-time latency < 300 ms for edits).
* **Trustworthy money flows** (discrepancy rate < 1% and audit trail for expenses).
* **Low effort exports** (calendar export success > 95%; no manual fix-ups needed).
* **Privacy & security by default** (all endpoints authenticated; PII encrypted at rest).

## Architecture at a Glance

* **Front-end (React):** React Frontend with state management and responsive UI.
* **Back-end (Spring Boot):** REST + WebSocket endpoints; Spring Security (JWT/OAuth2); role-based access; validation & rate-limiting.
* **Data layer:** SQL (Trips, ItineraryItems, Expenses, Users, Groups, Shares, Invitations, Notifications).
 
## Team Roles & Responsibilities

### **1) Product Manager & UX Lead - Asmi**

**Responsibilities:**

* Define MVP scope, roadmap, and user stories.
* Conduct user research and usability testing.
* Maintain backlog, prioritise features, and manage sprint planning.
* Work closely with the designer and developers to ensure a smooth user experience.

### **2) Front-end Engineer (React) - Masroor**

**Responsibilities:**

* Develop the responsive UI for itinerary editing, expense tracking, and calendar export.
* Implement state management, routing, and offline capabilities.
* Integrate WebSocket updates for real-time collaboration.
* Ensure accessibility and cross-browser compatibility.

### **3) Back-end Engineer (Spring Boot) - Kevin**

**Responsibilities:**

* Design and implement REST and WebSocket APIs.
* Build the database schema (SQL) and write secure data access logic.
* Implement authentication/authorization and role-based access control.
* Handle business logic for cost-splitting, notifications, and permissions.

### **4) Full-stack & Integration Engineer - Julian**

**Responsibilities:**

* Connect front-end and back-end with efficient API integration.
* Implement third-party integrations: calendar export, maps/places autocomplete, optional payment links.
* Handle file uploads for receipts with object storage.
* Write end-to-end tests across the main user journeys.

### **5) DevOps & QA Engineer - Ibrahim**

**Responsibilities:**

* Set up CI/CD pipelines and containerized deployments.
* Manage staging and production environments, monitoring, and alerting.
* Perform security scans and performance tuning.
* Own automated and manual testing to ensure stable releases.

## How to run

Open two terminals, one for backend and one for frontend

### Backend

* Open a terminal
* Set environmental variables to connect to database
* Run TripsyncApplication.java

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
