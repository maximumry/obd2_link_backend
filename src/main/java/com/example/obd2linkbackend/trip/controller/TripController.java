package com.example.obd2linkbackend.trip.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.dto.TripSummaryResponse;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @GetMapping("/")
    public String getMethodName() {
        return "index";
    }
    

    @GetMapping("/api/v1/trips/{tripId}")
    public ResponseEntity<TripSummaryResponse> getTrip(
        @PathVariable("tripId") UUID tripId,
        @AuthenticationPrincipal CustomUserDetails user
    ) {
        TripSummaryResponse trip = tripService.getTrip(tripId, user);
        return ResponseEntity.ok(trip);
    }
}
