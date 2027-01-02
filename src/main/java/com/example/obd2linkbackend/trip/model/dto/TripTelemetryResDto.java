package com.example.obd2linkbackend.trip.model.dto;

import java.util.List;

public record TripTelemetryResDto(
    List<TelemetrySampleResDto> samples,
    Long nextAfterSequence
) {}
