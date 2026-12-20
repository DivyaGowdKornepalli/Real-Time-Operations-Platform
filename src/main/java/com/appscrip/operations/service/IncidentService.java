
package com.appscrip.operations.service;

import java.util.List;
import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;

public interface IncidentService {

    List<Incident> getAllIncidents();

    Incident getIncidentById(Long id);

    List<Incident> getIncidentsByStatus(IncidentStatus status);

    Incident acknowledgeIncident(Long id);

    Incident resolveIncident(Long id);
}
