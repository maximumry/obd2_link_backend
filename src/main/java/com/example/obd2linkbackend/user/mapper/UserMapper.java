package com.example.obd2linkbackend.user.mapper;

import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.obd2linkbackend.trip.dto.TripSummaryResponse;
import com.example.obd2linkbackend.user.model.entity.UserEntity;

@Mapper 
public interface UserMapper {

    UserEntity getUser(Integer id);

    TripSummaryResponse getTripByUserId(@Param("userId") Integer userId, @Param("tripId") UUID tripId);

    Integer lockUserById(@Param("userId") Integer userId);
    
    void registerUser(UserEntity userEntity);
        
}
