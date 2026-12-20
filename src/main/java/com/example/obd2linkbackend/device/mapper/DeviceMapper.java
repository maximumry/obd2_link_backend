package com.example.obd2linkbackend.device.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.obd2linkbackend.device.model.entity.DeviceEntity;

@Mapper
public interface DeviceMapper {
    
    int insertDevice(DeviceEntity entity);

    DeviceEntity getDevice(@Param("userId") Integer userId);

    DeviceEntity updateDevice(@Param("userId") Integer userId,
        @Param("deviceId") String deviceId,
        @Param("tokenHash") String tokenHash);
}
