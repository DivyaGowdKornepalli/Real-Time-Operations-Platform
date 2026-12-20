
package com.appscrip.operations.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.appscrip.operations.entity.DeviceEvent;

public interface DeviceEventRepository
        extends JpaRepository<DeviceEvent, Long> {

    Optional<DeviceEvent> findByEventId(String eventId);

}
