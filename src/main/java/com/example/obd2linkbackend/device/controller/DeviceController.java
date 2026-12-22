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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping("/device")
    public ResponseEntity<DeviceResDto> insertDevice(@AuthenticationPrincipal CustomUserDetails user) {
        DeviceResDto dto = deviceService.insertDevice(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
    
    @GetMapping("/device")
    public ResponseEntity<DeviceResDto> getDevice(@AuthenticationPrincipal CustomUserDetails user) {
        DeviceResDto dto = deviceService.getDevice(user);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/device/token")
    public ResponseEntity<DeviceResDto> generateDeviceToken(@AuthenticationPrincipal CustomUserDetails user,
        @RequestHeader("X-Reauth-Token") String reauthToken
    ){
        DeviceResDto dto = deviceService.generateDeviceToken(user, reauthToken);
        return ResponseEntity.ok(dto);
    }
    
}
