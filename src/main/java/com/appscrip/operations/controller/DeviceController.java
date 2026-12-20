
package com.appscrip.operations.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.appscrip.operations.entity.Device;
import com.appscrip.operations.service.DeviceService;
import com.appscrip.operations.serviceImpl.DeviceServiceImpl;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceServiceImpl deviceServiceImpl;

    public DeviceController(
            DeviceService deviceService,
            DeviceServiceImpl deviceServiceImpl) {
        this.deviceService = deviceService;
        this.deviceServiceImpl = deviceServiceImpl;
    }

    @PostMapping
    public Device registerDevice(@RequestBody Device device) {
        return deviceService.registerDevice(device);
    }

    @GetMapping
    public List<Device> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/{id}")
    public Device getDeviceById(@PathVariable Long id) {
        return deviceService.getDeviceById(id);
    }

    @PostMapping("/{deviceId}/heartbeat")
    public Device heartbeat(@PathVariable String deviceId) {
        return deviceServiceImpl.updateHeartbeat(deviceId);
    }

}
