package com.example.obd2linkbackend.trip.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.model.dto.TripListResDto;
import com.example.obd2linkbackend.trip.model.dto.TripTelemetryResDto;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @GetMapping
    public ResponseEntity<TripListResDto> getTrips(
        @AuthenticationPrincipal CustomUserDetails user,
        @RequestParam(name = "limit", defaultValue = "20") int limit,
        @RequestParam(name = "cursor", required = false) String cursor
    ) {
        return ResponseEntity.ok(tripService.getTrips(user, limit, cursor));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResDto> getTrip(@PathVariable("tripId") UUID tripId, @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ofNullable(tripService.getTrip(user, tripId));
    }

    @GetMapping("/{tripId}/telemetry")
    public ResponseEntity<TripTelemetryResDto> getTripTelemetry(
        @PathVariable("tripId") UUID tripId,
        @AuthenticationPrincipal CustomUserDetails user,
        @RequestParam(name = "limit", defaultValue = "20") int limit,
        @RequestParam(name = "afterSequence", required = false) Long afterSequence
    ) {
        return ResponseEntity.ofNullable(tripService.getTripTelemetry(user, tripId, limit, afterSequence));
    }
}
