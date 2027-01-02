package com.example.obd2linkbackend.trip.mapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.obd2linkbackend.trip.model.dto.TelemetrySampleResDto;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;

@Mapper
public interface TripMapper {

    List<TripResDto> getTrips(
        @Param("userId") Integer userId,
        @Param("limit") int limit,
        @Param("cursorStartedAt") Instant cursorStartedAt,
        @Param("cursorTripId") UUID cursorTripId
    );

    TripResDto getTrip(@Param("userId")Integer userId, @Param("tripId") UUID tripId);

    List<TelemetrySampleResDto> getTripTelemetry(
        @Param("userId") Integer userId,
        @Param("tripId") UUID tripId,
        @Param("limit") int limit,
        @Param("afterSequence") Long afterSequence
    );

}
