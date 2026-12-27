package com.example.obd2linkbackend.trip.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.mapper.TripMapper;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;
import com.example.obd2linkbackend.trip.model.dto.TripListResDto;
import com.example.obd2linkbackend.trip.service.TripService;

import lombok.RequiredArgsConstructor;

/**
 * 走行データサービスの実装
 */
@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripMapper tripMapper;

    @Override
    public TripListResDto getTrips(CustomUserDetails user, int limit, String cursor) {
        if (limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limitは1〜100で指定してください");
        }

        Instant cursorStartedAt = null;
        UUID cursorTripId = null;
        if (cursor != null) {
            try {
                if (cursor.length() > 256) {
                    throw new IllegalArgumentException();
                }
                String decoded = new String(Base64.getUrlDecoder().decode(cursor), StandardCharsets.UTF_8);
                String[] parts = decoded.split("\\|", -1);
                if (parts.length != 2) {
                    throw new IllegalArgumentException();
                }
                cursorStartedAt = Instant.parse(parts[0]);
                cursorTripId = UUID.fromString(parts[1]);
                if (!cursorTripId.toString().equals(parts[1])) {
                    throw new IllegalArgumentException();
                }
            } catch (IllegalArgumentException | DateTimeParseException ex) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cursorの形式が正しくありません");
            }
        }

        // 1件多く取得し、次ページが存在するかを判定する
        List<TripResDto> trips = tripMapper.getTrips(
            user.getUserId(), limit + 1, cursorStartedAt, cursorTripId
        );
        if (trips.size() <= limit) {
            return new TripListResDto(trips, null);
        }

        List<TripResDto> items = trips.subList(0, limit);
        TripResDto last = items.get(items.size() - 1);
        String nextCursor = Base64.getUrlEncoder().withoutPadding().encodeToString(
            (last.getStartedAt() + "|" + last.getTripId()).getBytes(StandardCharsets.UTF_8)
        );
        return new TripListResDto(items, nextCursor);
    }

    @Override
    public TripResDto getTrip(CustomUserDetails user, UUID tripId) {
        return tripMapper.getTrip(user.getUserId(), tripId);
    }
    
}
