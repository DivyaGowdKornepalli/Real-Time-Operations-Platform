
package com.appscrip.operations.service;

import java.util.List;

import com.appscrip.operations.entity.Device;

public interface DeviceService {

    Device registerDevice(Device device);

    List<Device> getAllDevices();

    Device getDeviceById(Long id);

    Device updateHeartbeat(String deviceId);

}
