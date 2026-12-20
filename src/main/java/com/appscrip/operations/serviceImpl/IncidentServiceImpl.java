
package com.appscrip.operations.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;
import com.appscrip.operations.repository.IncidentRepository;
import com.appscrip.operations.service.IncidentService;

@Service
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentServiceImpl(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    @Override
    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    @Override
    public Incident getIncidentById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found"));
    }

    @Override
    public List<Incident> getIncidentsByStatus(IncidentStatus status) {
        return incidentRepository.findByStatus(status);
    }

    @Override
    public Incident acknowledgeIncident(Long id) {
        Incident incident = getIncidentById(id);

        incident.setStatus(IncidentStatus.ACKNOWLEDGED);
        incident.setAcknowledgedAt(LocalDateTime.now());

        return incidentRepository.save(incident);
    }

    @Override
    public Incident resolveIncident(Long id) {
        Incident incident = getIncidentById(id);

        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(LocalDateTime.now());

        return incidentRepository.save(incident);
    }
}
