
package com.appscrip.operations.serviceImpl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.appscrip.operations.entity.Device;
import com.appscrip.operations.entity.DeviceStatus;
import com.appscrip.operations.repository.DeviceRepository;
import com.appscrip.operations.service.DeviceService;

@Service
public class DeviceServiceImpl implements DeviceService {

    private final DeviceRepository deviceRepository;

    public DeviceServiceImpl(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    @Override
    public Device registerDevice(Device device) {
        device.setStatus(DeviceStatus.ONLINE);
        device.setCreatedAt(LocalDateTime.now());
        device.setLastSeen(LocalDateTime.now());
        return deviceRepository.save(device);
    }

    @Override
    public List<Device> getAllDevices() {
        return deviceRepository.findAll();
    }

    @Override
    public Device getDeviceById(Long id) {
        return deviceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Device not found"));
    }

    @Override
    public Device updateHeartbeat(String deviceId) {

        Device device = deviceRepository.findByDeviceId(deviceId)
                .orElseThrow(() -> new RuntimeException("Device not found"));

        device.setLastSeen(LocalDateTime.now());
        device.setStatus(DeviceStatus.ONLINE);

        return deviceRepository.save(device);
    }
}
