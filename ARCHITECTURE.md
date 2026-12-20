# System Architecture

## 1. Overview

The Real-Time Operations Platform uses a layered monolithic architecture built with Spring Boot and MySQL.

It receives device events through REST APIs, stores them in the database, evaluates configured alert rules, and creates incidents when conditions are matched.

## 2. Architecture Flow

```text
             Device / Postman
                    |
                    v
             REST Controllers
                    |
                    v
               Services
                    |
                    v
          Service Implementations
                    |
          +---------+---------+
          |         |         |
          v         v         v
       Device    Event     Incident
       Logic     Logic       Logic
          |         |         |
          +---------+---------+
                    |
                    v
               Repositories
                    |
                    v
               MySQL Database
```

## 3. Main Components

### Device Management
- Registers devices.
- Maintains ONLINE and OFFLINE status.
- Updates last-seen timestamps through heartbeat and event ingestion.

### Event Processing
- Receives device events.
- Validates JSON payloads.
- Rejects duplicate event IDs.
- Stores event timestamps and received timestamps.
- Handles out-of-order event timestamps when updating device activity.

### Rule Engine
Supports:
- Threshold-based rules.
- Event-type matching rules.
- Device-offline rules.

### Incident Management
- Creates incidents when rules match.
- Prevents duplicate active incidents for the same device and rule in normal sequential processing.
- Supports OPEN, ACKNOWLEDGED, and RESOLVED states.

### Device Monitoring
A scheduled background task checks device activity every 10 seconds and marks devices OFFLINE when they have not been seen for more than 60 seconds.

## 4. Database Entities

- Device
- DeviceEvent
- AlertRule
- Incident

## 5. Reliability Considerations

- Events are persisted in MySQL.
- Duplicate event IDs are checked before processing.
- Invalid JSON payloads are rejected.
- Database transactions are used during event processing.
- Scheduled monitoring detects inactive devices.
- MySQL preserves device, event, rule, and incident records across application restarts.

## 6. Future Improvements

- WebSocket integration for live dashboard updates.
- Durable asynchronous event processing.
- Transactional outbox for reliable event publishing.
- Configurable offline detection intervals.
- Device simulator with buffering and replay.
- Improved concurrent duplicate-event and incident protection.
- Retry handling for notification failures.
