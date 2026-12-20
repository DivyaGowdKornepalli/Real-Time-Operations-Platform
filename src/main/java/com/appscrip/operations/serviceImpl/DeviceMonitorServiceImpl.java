
package com.appscrip.operations.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.appscrip.operations.entity.Device;
import com.appscrip.operations.entity.DeviceStatus;
import com.appscrip.operations.entity.AlertRule;
import com.appscrip.operations.entity.Incident;
import com.appscrip.operations.entity.IncidentStatus;
import com.appscrip.operations.entity.RuleType;

import com.appscrip.operations.repository.DeviceRepository;
import com.appscrip.operations.repository.IncidentRepository;
import com.appscrip.operations.repository.AlertRuleRepository;

import com.appscrip.operations.service.DeviceMonitorService;

@Service
public class DeviceMonitorServiceImpl implements DeviceMonitorService {

    private final DeviceRepository deviceRepository;
    private final IncidentRepository incidentRepository;
    private final AlertRuleRepository ruleRepository;

    public DeviceMonitorServiceImpl(
            DeviceRepository deviceRepository,
            IncidentRepository incidentRepository,
            AlertRuleRepository ruleRepository) {

        this.deviceRepository = deviceRepository;
        this.incidentRepository = incidentRepository;
        this.ruleRepository = ruleRepository;
    }

    @Override
    @Scheduled(fixedRate = 10000)
    public void checkOfflineDevices() {

        LocalDateTime cutoffTime = LocalDateTime.now().minusSeconds(60);

        List<Device> devices = deviceRepository.findByStatusAndLastSeenBefore(
                DeviceStatus.ONLINE, cutoffTime);

        List<AlertRule> rules = ruleRepository.findByEnabledTrue();

        for (Device device : devices) {

            device.setStatus(DeviceStatus.OFFLINE);
            deviceRepository.save(device);

            for (AlertRule rule : rules) {

                if (rule.getRuleType() == RuleType.DEVICE_OFFLINE) {

                    List<Incident> existingIncidents =
                            incidentRepository.findByDeviceIdAndRuleId(
                                    device.getDeviceId(), rule.getId());

                    boolean alreadyExists = false;

                    for (Incident incident : existingIncidents) {
                        if (incident.getStatus() == IncidentStatus.OPEN
                                || incident.getStatus() == IncidentStatus.ACKNOWLEDGED) {
                            alreadyExists = true;
                            break;
                        }
                    }

                    if (!alreadyExists) {

                        Incident incident = new Incident();

                        incident.setDeviceId(device.getDeviceId());
                        incident.setRuleId(rule.getId());
                        incident.setTitle(rule.getRuleName());
                        incident.setDescription(
                                "Device " + device.getDeviceId()
                                + " has been offline for more than 60 seconds.");

                        incident.setSeverity(rule.getSeverity());
                        incident.setStatus(IncidentStatus.OPEN);
                        incident.setCreatedAt(LocalDateTime.now());

                        incidentRepository.save(incident);

                        System.out.println("Offline incident created for: "
                                + device.getDeviceId());
                    }
                }
            }

            System.out.println("Device is OFFLINE: " + device.getDeviceId());
        }
    }
}
