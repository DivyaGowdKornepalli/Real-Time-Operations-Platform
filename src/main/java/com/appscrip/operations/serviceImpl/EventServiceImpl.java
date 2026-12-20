
package com.appscrip.operations.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.appscrip.operations.entity.AlertRule;
import com.appscrip.operations.entity.Device;
import com.appscrip.operations.entity.DeviceEvent;
import com.appscrip.operations.entity.DeviceStatus;
import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;
import com.appscrip.operations.entity.RuleType;

import com.appscrip.operations.repository.DeviceEventRepository;
import com.appscrip.operations.repository.DeviceRepository;
import com.appscrip.operations.repository.AlertRuleRepository;
import com.appscrip.operations.repository.IncidentRepository;

import com.appscrip.operations.service.EventService;

@Service
public class EventServiceImpl implements EventService {

    private final DeviceEventRepository eventRepository;
    private final DeviceRepository deviceRepository;
    private final AlertRuleRepository ruleRepository;
    private final IncidentRepository incidentRepository;
    private final ObjectMapper objectMapper;

    public EventServiceImpl(
            DeviceEventRepository eventRepository,
            DeviceRepository deviceRepository,
            AlertRuleRepository ruleRepository,
            IncidentRepository incidentRepository,
            ObjectMapper objectMapper) {

        this.eventRepository = eventRepository;
        this.deviceRepository = deviceRepository;
        this.ruleRepository = ruleRepository;
        this.incidentRepository = incidentRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public DeviceEvent receiveEvent(DeviceEvent event) {

        // Validate JSON payload
        try {
            JsonNode payload = objectMapper.readTree(event.getPayload());

            if (payload == null || !payload.isObject()) {
                throw new IllegalArgumentException(
                        "Event payload must be a valid JSON object");
            }

        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Invalid JSON payload: " + e.getMessage());
        }

        // Check duplicate event
        if (eventRepository.findByEventId(event.getEventId()).isPresent()) {
            throw new RuntimeException("Duplicate event received");
        }

        // Set received time
        event.setReceivedAt(LocalDateTime.now());
        event.setProcessingStatus("RECEIVED");

        // Save event
        DeviceEvent savedEvent = eventRepository.save(event);

        // Find device
        Device device = deviceRepository.findByDeviceId(event.getDeviceId())
                .orElseThrow(() -> new RuntimeException("Device not found"));

        LocalDateTime now = LocalDateTime.now();

        // Update device status
        device.setLastSeen(now);
        device.setStatus(DeviceStatus.ONLINE);

        // Update lastEventAt only if event is newer
        if (event.getEventTimestamp() != null &&
                (device.getLastEventAt() == null ||
                event.getEventTimestamp().isAfter(device.getLastEventAt()))) {

            device.setLastEventAt(event.getEventTimestamp());
        }

        deviceRepository.save(device);

        // Check alert rules
        checkRules(savedEvent);

        // Update processing status
        savedEvent.setProcessingStatus("PROCESSED");

        return eventRepository.save(savedEvent);
    }

    private void checkRules(DeviceEvent event) {

        List<AlertRule> rules = ruleRepository.findByEnabledTrue();

        for (AlertRule rule : rules) {

            boolean matched = false;

            if (rule.getRuleType() == RuleType.THRESHOLD) {
                matched = checkThresholdRule(rule, event);
            }
            else if (rule.getRuleType() == RuleType.EVENT_TYPE) {
                matched = checkEventTypeRule(rule, event);
            }

            if (matched) {
                createIncident(rule, event);
            }
        }
    }

    private boolean checkThresholdRule(AlertRule rule, DeviceEvent event) {

        try {

            if (rule.getEventType() != null &&
                    !rule.getEventType().equalsIgnoreCase(event.getEventType())) {
                return false;
            }

            JsonNode payload = objectMapper.readTree(event.getPayload());

            String field = rule.getConditionField();

            if (field == null || !payload.has(field)
                    || !payload.get(field).isNumber()) {
                return false;
            }

            double actualValue = payload.get(field).asDouble();

            if (rule.getThresholdValue() == null || rule.getOperator() == null) {
                return false;
            }

            double threshold = rule.getThresholdValue();
            String operator = rule.getOperator();

            if ("GREATER_THAN".equalsIgnoreCase(operator)) {
                return actualValue > threshold;
            }
            else if ("LESS_THAN".equalsIgnoreCase(operator)) {
                return actualValue < threshold;
            }
            else if ("EQUAL".equalsIgnoreCase(operator)) {
                return actualValue == threshold;
            }

            return false;

        } catch (Exception e) {

            System.out.println(
                    "Error checking threshold rule: " + e.getMessage());

            return false;
        }
    }

    private boolean checkEventTypeRule(AlertRule rule, DeviceEvent event) {

        return rule.getEventType() != null
                && rule.getEventType().equalsIgnoreCase(event.getEventType());
    }

    private void createIncident(AlertRule rule, DeviceEvent event) {

        // Check existing incidents for this device
        List<Incident> existingIncidents =
                incidentRepository.findByDeviceId(event.getDeviceId());

        for (Incident existing : existingIncidents) {

            if (existing.getRuleId() != null
                    && existing.getRuleId().equals(rule.getId())
                    && (existing.getStatus() == IncidentStatus.OPEN
                    || existing.getStatus() == IncidentStatus.ACKNOWLEDGED)) {

                return;
            }
        }

        // Create new incident
        Incident incident = new Incident();

        incident.setDeviceId(event.getDeviceId());
        incident.setRuleId(rule.getId());
        incident.setEventId(event.getId());
        incident.setTitle(rule.getRuleName());

        incident.setDescription(
                "Rule matched for device " + event.getDeviceId()
                + ". Event type: " + event.getEventType()
                + ". Payload: " + event.getPayload()
        );

        incident.setSeverity(rule.getSeverity());
        incident.setStatus(IncidentStatus.OPEN);
        incident.setCreatedAt(LocalDateTime.now());

        incidentRepository.save(incident);

        System.out.println(
                "Incident created for device: " + event.getDeviceId());
    }

    @Override
    public List<DeviceEvent> getAllEvents() {
        return eventRepository.findAll();
    }
}
