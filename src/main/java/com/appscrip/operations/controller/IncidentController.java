
package com.appscrip.operations.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;
import com.appscrip.operations.service.IncidentService;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @GetMapping
    public List<Incident> getAllIncidents() {
        return incidentService.getAllIncidents();
    }

    @GetMapping("/{id}")
    public Incident getIncidentById(@PathVariable Long id) {
        return incidentService.getIncidentById(id);
    }

    @GetMapping("/status/{status}")
    public List<Incident> getIncidentsByStatus(@PathVariable IncidentStatus status) {
        return incidentService.getIncidentsByStatus(status);
    }

    @PutMapping("/{id}/acknowledge")
    public Incident acknowledgeIncident(@PathVariable Long id) {
        return incidentService.acknowledgeIncident(id);
    }

    @PutMapping("/{id}/resolve")
    public Incident resolveIncident(@PathVariable Long id) {
        return incidentService.resolveIncident(id);
    }
}
