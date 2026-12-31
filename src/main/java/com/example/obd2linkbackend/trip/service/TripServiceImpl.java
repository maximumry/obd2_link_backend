package com.example.obd2linkbackend.trip.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.dto.TripSummaryResponse;
import com.example.obd2linkbackend.user.mapper.UserMapper;

import lombok.RequiredArgsConstructor;

/**
 * 走行データサービスの実装
 */
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final UserMapper userMapper;

    @Override
    public TripSummaryResponse getTrip(UUID tripId, CustomUserDetails user) {
        return userMapper.getTripByUserId(user.getUserId(), tripId);
    }
    
}
