package com.example.obd2linkbackend.trip.model.dto;

import java.time.Instant;
import java.util.UUID;

import lombok.Data;

@Data
public class TripResDto {

    private UUID tripId;

    private String deviceId;

    private Instant startedAt;

    private Instant endedAt;

}
