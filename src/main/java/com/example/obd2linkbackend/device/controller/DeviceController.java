package com.example.obd2linkbackend.device.controller;

import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;
import com.example.obd2linkbackend.device.service.DeviceService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;

    @PostMapping("path")
    public ResponseEntity<DeviceResDto> insertDevice(@RequestBody String entity) {

    }
    
    
}
