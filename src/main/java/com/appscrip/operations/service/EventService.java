package com.appscrip.operations.service;

import java.util.List;

import com.appscrip.operations.entity.DeviceEvent;

public interface EventService {

    DeviceEvent receiveEvent(DeviceEvent event);

    List<DeviceEvent> getAllEvents();

}