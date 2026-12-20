
package com.appscrip.operations.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.appscrip.operations.entity.DeviceEvent;
import com.appscrip.operations.service.EventService;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeviceEvent receiveEvent(@RequestBody DeviceEvent event) {

        if (event.getEventId() == null || event.getEventId().isBlank()) {
            throw new IllegalArgumentException("Event ID is required");
        }

        if (event.getDeviceId() == null || event.getDeviceId().isBlank()) {
            throw new IllegalArgumentException("Device ID is required");
        }

        if (event.getEventType() == null || event.getEventType().isBlank()) {
            throw new IllegalArgumentException("Event type is required");
        }

        if (event.getPayload() == null || event.getPayload().isBlank()) {
            throw new IllegalArgumentException("Event payload is required");
        }

        return eventService.receiveEvent(event);
    }

    @GetMapping
    public List<DeviceEvent> getAllEvents() {
        return eventService.getAllEvents();
    }
}
