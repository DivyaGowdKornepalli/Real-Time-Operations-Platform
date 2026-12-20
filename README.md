# Real-Time Operations Platform

## Project Overview
A Spring Boot-based Real-Time Operations Platform designed to monitor connected devices, process incoming events, evaluate alert rules, and manage incidents.

The platform helps operators monitor device health, detect abnormal conditions, and respond to incidents.

## Technologies Used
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
- Apache Tomcat

## Features
- Device registration and monitoring.
- Device heartbeat management.
- Event ingestion and JSON payload validation.
- Duplicate event detection.
- Out-of-order event timestamp handling.
- Configurable threshold and event-type rules.
- Automatic offline device detection.
- Automatic incident creation.
- Incident acknowledgement and resolution.
- Scheduled background monitoring.
- MySQL persistence.

## Architecture

The application follows a layered architecture:

Controller → Service → Service Implementation → Repository → MySQL Database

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
| PUT | `/api/incidents/{id}/acknowledge` | Acknowledge incident |
| PUT | `/api/incidents/{id}/resolve` | Resolve incident |

## Database Configuration

Create or use a MySQL database named:

`operations_platform`

Configure the database username and password in `src/main/resources/application.properties`.

## Running the Application

### Using Eclipse
1. Import the Maven project.
2. Update MySQL database credentials.
3. Run `OperationsPlatformApplication.java`.

### Using Executable JAR
Build the project:

```bash
mvn clean package
```

Run the generated JAR:

```bash
java -jar target/operations-platform-0.0.1-SNAPSHOT.jar
```

The application runs at:

`http://localhost:8080`

## Testing

The backend APIs were tested using Postman.

Tested functionality includes:
- Device registration and retrieval.
- Event ingestion and JSON validation.
- Duplicate event rejection.
- Threshold-based incident creation.
- Automatic offline detection.
- Device heartbeat and reconnection.
- Incident acknowledgement and resolution.
- Executable JAR startup and MySQL connectivity.

## Future Enhancements
- React-based real-time operator dashboard.
- WebSocket-based live updates.
- Device simulator with offline buffering and event replay.
- Improved asynchronous event processing and notification handling.
