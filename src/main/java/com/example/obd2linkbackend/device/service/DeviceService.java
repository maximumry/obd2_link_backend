package com.example.obd2linkbackend.device.service;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;

@Service
public interface DeviceService {

    DeviceResDto insertDevice(CustomUserDetails user);

    DeviceResDto getDevice(CustomUserDetails user);

    DeviceResDto generateDeviceToken(CustomUserDetails user, String reauthToken);
}
