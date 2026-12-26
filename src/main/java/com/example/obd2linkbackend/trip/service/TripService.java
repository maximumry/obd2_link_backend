package com.example.obd2linkbackend.trip.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;

/**
 * 走行データサービス
 * TripServiceImpl.javaで実装する
 */
@Service
public interface TripService {

    /**
     * 走行データ一覧の取得
     */
    List<TripResDto> getTrips(CustomUserDetails user);

    /**
     * tripIdに基づいた走行データ取得
     */
    TripResDto getTrip(CustomUserDetails user, UUID tripId);

}
