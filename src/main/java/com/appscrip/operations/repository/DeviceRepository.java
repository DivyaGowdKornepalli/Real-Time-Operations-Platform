
package com.appscrip.operations.repository;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appscrip.operations.entity.Device;
import com.appscrip.operations.entity.DeviceStatus;

public interface DeviceRepository extends JpaRepository<Device, Long> {

    Optional<Device> findByDeviceId(String deviceId);

    List<Device> findByStatusAndLastSeenBefore(
            DeviceStatus status, LocalDateTime time);

}
