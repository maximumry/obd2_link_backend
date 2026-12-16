package com.example.obd2linkbackend.device.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;
import com.example.obd2linkbackend.device.service.DeviceService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping("path")
    public ResponseEntity<DeviceResDto> insertDevice(@AuthenticationPrincipal CustomUserDetails user) {
        DeviceResDto dto = deviceService.insertDevice(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
    
    
}
