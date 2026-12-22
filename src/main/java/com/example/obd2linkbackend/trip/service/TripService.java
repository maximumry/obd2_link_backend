package com.example.obd2linkbackend.trip.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.trip.dto.TripSummaryResponse;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;

/**
 * 走行データサービス
 * TripServiceImpl.javaで実装する
 */
@Service
public interface TripService {

    /**
     * 一回の走行データの取得
     */
    TripSummaryResponse getTrip(UUID tripId);

    /**
     * 走行データ一覧の取得
     */
    List<TripResDto> getTrips();

}
