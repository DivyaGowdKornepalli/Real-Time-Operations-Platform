
package com.appscrip.operations.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(IncidentStatus status);

    List<Incident> findByDeviceId(String deviceId);

    List<Incident> findByDeviceIdAndRuleId(String deviceId, Long ruleId);

}
