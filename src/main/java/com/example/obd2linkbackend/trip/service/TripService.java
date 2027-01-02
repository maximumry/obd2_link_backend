package com.example.obd2linkbackend.trip.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.model.dto.TripListResDto;
import com.example.obd2linkbackend.trip.model.dto.TripTelemetryResDto;

/**
 * 走行データサービス
 * TripServiceImpl.javaで実装する
 */
@Service
public interface TripService {

    /**
     * 走行データ一覧の取得
     */
    TripListResDto getTrips(CustomUserDetails user, int limit, String cursor);

    /**
     * tripIdに基づいた走行データ取得
     */
    TripResDto getTrip(CustomUserDetails user, UUID tripId);

    TripTelemetryResDto getTripTelemetry(CustomUserDetails user, UUID tripId, int limit, Long afterSequence);

}
