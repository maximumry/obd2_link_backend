package com.example.obd2linkbackend.trip.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.trip.mapper.TripMapper;
import com.example.obd2linkbackend.trip.model.dto.TelemetrySampleResDto;
import com.example.obd2linkbackend.trip.model.dto.TripListResDto;
import com.example.obd2linkbackend.trip.model.dto.TripResDto;

class TripServiceImplTest {

    private final TripMapper mapper = mock(TripMapper.class);
    private final CustomUserDetails user = mock(CustomUserDetails.class);
    private final TripServiceImpl service = new TripServiceImpl(mapper);

    @BeforeEach
    void setUp() {
        when(user.getUserId()).thenReturn(7);
    }

    @Test
    void returnsNextCursorFromLastReturnedTripAndUsesItForNextPage() {
        Instant startedAt = Instant.parse("2026-12-26T06:00:00.123456Z");
        TripResDto first = trip("00000000-0000-0000-0000-000000000003", startedAt);
        TripResDto second = trip("00000000-0000-0000-0000-000000000002", startedAt);
        TripResDto third = trip("00000000-0000-0000-0000-000000000001", startedAt);
        when(mapper.getTrips(7, 3, null, null)).thenReturn(List.of(first, second, third));

        TripListResDto page = service.getTrips(user, 2, null);
        assertEquals(List.of(first, second), page.items());
        assertNotNull(page.nextCursor());
        assertEquals(startedAt + "|" + second.getTripId(),
            new String(Base64.getUrlDecoder().decode(page.nextCursor()), StandardCharsets.UTF_8));

        when(mapper.getTrips(7, 3, startedAt, second.getTripId())).thenReturn(List.of(third));
        TripListResDto nextPage = service.getTrips(user, 2, page.nextCursor());
        assertEquals(List.of(third), nextPage.items());
        assertNull(nextPage.nextCursor());
        verify(mapper).getTrips(7, 3, startedAt, second.getTripId());
    }

    @Test
    void returnsEmptyPageWithoutCursor() {
        when(mapper.getTrips(7, 21, null, null)).thenReturn(List.of());
        TripListResDto page = service.getTrips(user, 20, null);
        assertTrue(page.items().isEmpty());
        assertNull(page.nextCursor());
    }

    @Test
    void exactlyOnePageDoesNotHaveNextCursor() {
        TripResDto item = trip("00000000-0000-0000-0000-000000000001", Instant.EPOCH);
        when(mapper.getTrips(7, 2, null, null)).thenReturn(List.of(item));
        assertNull(service.getTrips(user, 1, null).nextCursor());
    }

    @Test
    void acceptsMaximumLimit() {
        when(mapper.getTrips(7, 101, null, null)).thenReturn(List.of());
        service.getTrips(user, 100, null);
        verify(mapper).getTrips(7, 101, null, null);
    }

    @Test
    void rejectsInvalidLimitAndCursorBeforeQueryingDatabase() {
        assertBadRequest(() -> service.getTrips(user, 0, null));
        assertBadRequest(() -> service.getTrips(user, 101, null));
        assertBadRequest(() -> service.getTrips(user, 20, ""));
        assertBadRequest(() -> service.getTrips(user, 20, "not!base64"));
        assertBadRequest(() -> service.getTrips(user, 20, encode("invalid-date|00000000-0000-0000-0000-000000000001")));
        assertBadRequest(() -> service.getTrips(user, 20, encode("2026-12-26T00:00:00Z|invalid-uuid")));
        verifyNoInteractions(mapper);
    }

    private static void assertBadRequest(Runnable call) {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, call::run);
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void telemetryCursorUsesLastSampleReturnedToCaller() {
        UUID tripId = UUID.randomUUID();
        var first = new TelemetrySampleResDto();
        first.setSequence(0);
        var second = new TelemetrySampleResDto();
        second.setSequence(3);
        when(mapper.getTripTelemetry(7, tripId, 2, null)).thenReturn(List.of(first, second));
        when(mapper.getTripTelemetry(7, tripId, 2, 0L)).thenReturn(List.of(second));

        var page = service.getTripTelemetry(user, tripId, 1, null);
        assertEquals(List.of(first), page.samples());
        assertEquals(0L, page.nextAfterSequence());

        var lastPage = service.getTripTelemetry(user, tripId, 1, page.nextAfterSequence());
        assertEquals(List.of(second), lastPage.samples());
        assertNull(lastPage.nextAfterSequence());
    }

    @Test
    void telemetryDistinguishesEmptyPageFromUnavailableTrip() {
        UUID tripId = UUID.randomUUID();
        when(mapper.getTripTelemetry(7, tripId, 21, null)).thenReturn(List.of());
        when(mapper.getTrip(7, tripId)).thenReturn(new TripResDto()).thenReturn(null);

        var page = service.getTripTelemetry(user, tripId, 20, null);
        assertTrue(page.samples().isEmpty());
        assertNull(page.nextAfterSequence());
        assertNull(service.getTripTelemetry(user, tripId, 20, null));
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static TripResDto trip(String id, Instant startedAt) {
        TripResDto dto = new TripResDto();
        dto.setTripId(UUID.fromString(id));
        dto.setStartedAt(startedAt);
        return dto;
    }
}
