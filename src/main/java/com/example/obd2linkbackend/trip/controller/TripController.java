package com.example.obd2linkbackend.trip.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;


// @RestController("/api/trips/")
@Controller
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @GetMapping("/trips")
    public ResponseEntity<List<TripResDto>> getTrips(@AuthenticationPrincipal CustomUserDetails user) {
        List<TripResDto> tripList = tripService.getTrips(user);
        return ResponseEntity.ok(tripList);
    }

    @GetMapping("/trips/{tripId}")
    public ResponseEntity<TripResDto> getTrip(
            @PathVariable("tripId") UUID tripId,
            @AuthenticationPrincipal CustomUserDetails user) {
        if (user == null || user.getUserId() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return tripService.getTrips(user).stream()
                .filter(trip -> tripId.equals(trip.getTripId()))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
