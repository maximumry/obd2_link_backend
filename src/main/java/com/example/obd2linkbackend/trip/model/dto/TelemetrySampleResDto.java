package com.example.obd2linkbackend.trip.model.dto;

import java.time.Instant;

import lombok.Data;

@Data
public class TelemetrySampleResDto {

    private long sequence;
    private Instant timestamp;
    private Double rpm;
    private Double speedKmh;
    private Double throttlePct;
    private Double coolantC;
    private Double intakeAirC;
    private Double latitude;
    private Double longitude;
    private Double altitude;
    private Double gpsSpeedKmh;
}
