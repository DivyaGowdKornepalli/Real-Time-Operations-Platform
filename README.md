# Real-Time Operations Platform

## Project Overview

A full-stack Real-Time Operations Platform designed to monitor connected devices, process incoming events, evaluate configurable alert rules, and manage incidents.

The platform provides operators with a dashboard to monitor device health, view incoming events, identify abnormal conditions, and respond to incidents.

## Technologies Used

### Backend
- Java 21
- Spring Boot 4.2.1
- Spring Web
- Spring Data JPA
- Hibernate
- MySQL 8.0
- Maven
- REST APIs
- Spring Scheduler
- Spring Boot Actuator
- Jackson

### Frontend
- React.js
- Vite
- Tailwind CSS
- JavaScript
- HTML and CSS

## Features

### Device Management
- Device registration and monitoring.
- Device heartbeat management.
- Online and offline status tracking.
- Last-seen timestamp tracking.

### Event Processing
- Device event ingestion through REST APIs.
- JSON payload validation.
- Duplicate event detection.
- Out-of-order event timestamp handling.
- Event persistence in MySQL.

### Alert Rules and Incidents
- Configurable threshold-based rules.
- Event-type-based rules.
- Automatic offline device detection.
- Automatic incident creation.
- Prevention of duplicate active incidents for the same device and rule.
- Incident acknowledgement and resolution.

### Operator Dashboard
- Device monitoring dashboard.
- Live event listing with periodic REST API refresh.
- Alert rule management.
- Incident monitoring.
- Incident acknowledgement and resolution.
- Overview statistics.

## Architecture

The application follows a layered backend architecture:

Controller → Service → Service Implementation → Repository → MySQL Database

The React frontend communicates with the Spring Boot backend through REST APIs.

## API Endpoints

### Devices

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/devices` | Register a device |
| GET | `/api/devices` | Get all devices |
| GET | `/api/devices/{id}` | Get device by ID |
| POST | `/api/devices/{deviceId}/heartbeat` | Update heartbeat |

### Events

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/events` | Ingest a device event |
| GET | `/api/events` | Get all events |

### Rules

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/rules` | Create an alert rule |
| GET | `/api/rules` | Get all rules |
| GET | `/api/rules/{id}` | Get rule by ID |

### Incidents

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/incidents` | Get all incidents |
| GET | `/api/incidents/{id}` | Get incident by ID |
| GET | `/api/incidents/status/{status}` | Filter incidents by status |
| PUT | `/api/incidents/{id}/acknowledge` | Acknowledge an incident |
| PUT | `/api/incidents/{id}/resolve` | Resolve an incident |

## Database Configuration

The application uses MySQL.

Database name:

`operations_platform`

Configure the database credentials using environment variables:

- `DB_USERNAME` – MySQL username (defaults to `root`).
- `DB_PASSWORD` – MySQL password.

Do not commit database passwords or other secrets to GitHub.

## Running the Application

### Prerequisites

- Java 21
- Maven
- MySQL 8.0
- Node.js and npm
- Eclipse IDE or another Java IDE
- VS Code or another frontend editor

### 1. Clone the Repository

```bash
git clone https://github.com/DivyaGowdKornepalli/Real-Time-Operations-Platform.git
cd Real-Time-Operations-Platform
```

### 2. Configure MySQL Credentials

Set the environment variables before starting the backend.

Windows Command Prompt:

```cmd
set DB_USERNAME=root
set DB_PASSWORD=your_mysql_password
```

Replace `your_mysql_password` with your actual MySQL password. Do not commit it.

### 3. Start the Backend

Import the project as an existing Maven project in Eclipse.

Alternatively, from the project root, run:

```bash
mvn clean package
```

Then run the generated JAR:

```bash
java -jar target/operations-platform-0.0.1-SNAPSHOT.jar
```

The backend runs at:

`http://localhost:8080`

### 4. Start the Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The React dashboard runs at:

`http://localhost:5173`

Make sure the Spring Boot backend and MySQL database are running before using the dashboard.

## Testing

Backend APIs were tested using Postman.

Tested functionality includes:

- Device registration and retrieval.
- Event ingestion and JSON validation.
- Duplicate event rejection.
- Threshold-based incident creation.
- Automatic offline detection.
- Device heartbeat and reconnection.
- Incident acknowledgement and resolution.
- Executable JAR startup and MySQL connectivity.

The frontend dashboard was tested with the running backend.

## Current Implementation Notes

- Dashboard data is refreshed periodically through REST API calls.
- Device offline detection uses scheduled background checks.
- Event processing and rule evaluation currently happen synchronously.
- WebSocket-based live updates and asynchronous event processing are not yet implemented.

## Future Enhancements

- WebSocket-based live dashboard updates.
- Asynchronous event processing and buffering.
- Retry mechanisms and event replay.
- Improved notification handling.
- Automated integration and reliability testing.

## GitHub Repository

https://github.com/DivyaGowdKornepalli/Real-Time-Operations-Platform