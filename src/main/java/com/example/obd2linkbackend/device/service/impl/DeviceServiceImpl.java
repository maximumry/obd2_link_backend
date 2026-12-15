package com.example.obd2linkbackend.device.service.impl;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.device.mapper.DeviceMapper;
import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;
import com.example.obd2linkbackend.device.service.DeviceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private DeviceMapper deviceMapper;

    @Override
    public DeviceResDto insertDevice(){

    }
    
}
