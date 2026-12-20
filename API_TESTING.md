# API Testing Documentation

## Testing Environment
- Tool: Postman
- Backend: Spring Boot
- Base URL: `http://localhost:8080`
- Database: MySQL

## 1. Device Registration

**POST** `/api/devices`

Request:
```json
{
  "deviceId": "DEV001",
  "deviceName": "Temperature Sensor",
  "location": "Bengaluru"
}
```

Expected: Device registered with ONLINE status.

## 2. Event Ingestion

**POST** `/api/events`

Request:
```json
{
  "eventId": "EVT001",
  "deviceId": "DEV001",
  "eventType": "TEMPERATURE",
  "payload": "{\"temperature\":85}",
  "eventTimestamp": "2026-12-20T12:10:00"
}
```

Expected: Event saved and processed.

## 3. Duplicate Event Validation

Send the same event ID again.

Expected: Duplicate event rejected.

## 4. Invalid JSON Validation

Send an event with an invalid payload:

```json
{
  "eventId": "EVT007",
  "deviceId": "DEV001",
  "eventType": "TEMPERATURE",
  "payload": "{\"temperature\":}",
  "eventTimestamp": "2026-12-20T13:01:00"
}
```

Expected: HTTP 400 Bad Request.

## 5. Threshold Rule Creation

**POST** `/api/rules`

Request:
```json
{
  "ruleName": "High Temperature Alert",
  "ruleType": "THRESHOLD",
  "eventType": "TEMPERATURE",
  "conditionField": "temperature",
  "operator": "GREATER_THAN",
  "thresholdValue": 80,
  "severity": "HIGH",
  "enabled": true
}
```

Expected: Rule created successfully.

## 6. Incident Management

- GET `/api/incidents` — retrieve incidents.
- PUT `/api/incidents/2/acknowledge` — acknowledge incident.
- PUT `/api/incidents/2/resolve` — resolve incident.

Expected: Incident status and timestamps updated.

## 7. Device Heartbeat

**POST** `/api/devices/DEV001/heartbeat`

Expected: Device last-seen time updated and status changed to ONLINE.

## 8. Offline Device Detection

Stop sending events and heartbeats for more than 60 seconds.

Expected:
- Device status changes to OFFLINE.
- An offline incident is created when an enabled offline rule exists.

## 9. Executable JAR Test

Command:

```bash
java -jar target/operations-platform-0.0.1-SNAPSHOT.jar
```

Expected:
- Spring Boot starts successfully.
- Tomcat starts on port 8080.
- MySQL connection succeeds.
- REST APIs respond successfully.
