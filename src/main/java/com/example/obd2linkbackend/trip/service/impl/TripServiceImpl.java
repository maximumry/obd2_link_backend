package com.example.obd2linkbackend.trip.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.mapper.TripMapper;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;

/**
 * 走行データサービスの実装
 */
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripMapper tripMapper;

    @Override
    public List<TripResDto> getTrips(CustomUserDetails user) {
        return tripMapper.getTrips(user.getUserId());
    }

    @Override
    public TripResDto getTrip(CustomUserDetails user, UUID tripId) {
        return tripMapper.getTrip(user.getUserId(), tripId);
    }
    
}
