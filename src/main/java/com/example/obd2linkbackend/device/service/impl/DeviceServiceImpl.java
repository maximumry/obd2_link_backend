package com.example.obd2linkbackend.device.service.impl;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.device.mapper.DeviceMapper;
import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;
import com.example.obd2linkbackend.device.model.entity.DeviceEntity;
import com.example.obd2linkbackend.device.service.DeviceService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceMapper deviceMapper;
    private final SecureRandom secureRandom;

    @Override
    public DeviceResDto insertDevice(CustomUserDetails user){
        // entityにDBに保存する値を設定
        DeviceEntity entity = new DeviceEntity();
        entity.setUserId(user.getUserId());

        String deviceId = UUID.randomUUID().toString();
        entity.setId(deviceId);

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String tokenHash = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
        entity.setTokenHash(tokenHash);

        deviceMapper.insertDevice(entity);

        //レスポンス用DTOに詰め替えて戻り値にする
        DeviceResDto dto = new DeviceResDto();
        dto.setDeviceId(deviceId);
        dto.setUserId(user.getUserId());
        dto.setTokenHash(tokenHash);
        return dto;
    }
    
}
