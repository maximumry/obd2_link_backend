package com.example.obd2linkbackend.device.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.example.obd2linkbackend.device.model.entity.DeviceEntity;

@Mapper
public interface DeviceMapper {
    
    int insertDevice(DeviceEntity entity);
}
