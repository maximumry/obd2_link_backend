package com.example.obd2linkbackend.trip.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;


@RestController
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;

    @GetMapping
    public ResponseEntity<List<TripResDto>> getTrips(@AuthenticationPrincipal CustomUserDetails user) {
        List<TripResDto> tripList = tripService.getTrips(user);
        return ResponseEntity.ok(tripList);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResDto> getTrip(@PathVariable("tripId") UUID tripId, @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ofNullable(tripService.getTrip(user, tripId));
    }
}