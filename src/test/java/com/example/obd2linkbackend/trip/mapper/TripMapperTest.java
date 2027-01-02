package com.example.obd2linkbackend.trip.mapper;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

class TripMapperTest {

    @Test
    void firstAndNextPageUseOwnerFilterDeletionFilterAndStableOrdering() throws Exception {
        Configuration configuration = new Configuration();
        String resource = "com/example/obd2linkbackend/trip/mapper/TripMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }

        Map<String, Object> params = new HashMap<>();
        params.put("userId", 7);
        params.put("limit", 21);
        params.put("cursorStartedAt", null);
        params.put("cursorTripId", null);

        var statement = configuration.getMappedStatement(TripMapper.class.getName() + ".getTrips");
        BoundSql first = statement.getBoundSql(params);
        String firstSql = normalize(first.getSql());
        assertTrue(firstSql.contains("WHERE d.user_id = ? AND t.deleted_at IS NULL"));
        assertTrue(firstSql.contains("ORDER BY t.started_at DESC, t.trip_id DESC LIMIT ?"));
        assertFalse(firstSql.contains("(t.started_at, t.trip_id) <"));
        assertEquals(2, first.getParameterMappings().size());

        params.put("cursorStartedAt", Instant.EPOCH);
        params.put("cursorTripId", UUID.randomUUID());
        BoundSql next = statement.getBoundSql(params);
        String nextSql = normalize(next.getSql());
        assertTrue(nextSql.contains("WHERE d.user_id = ? AND t.deleted_at IS NULL"));
        assertTrue(nextSql.contains("AND (t.started_at, t.trip_id) < (?, ?)"));
        assertTrue(nextSql.contains("ORDER BY t.started_at DESC, t.trip_id DESC LIMIT ?"));
        assertEquals(4, next.getParameterMappings().size());
    }

    private static String normalize(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }

    @Test
    void telemetryQueryFiltersByOwnerAndAppliesSequenceCursorOnlyWhenPresent() throws Exception {
        Configuration configuration = new Configuration();
        String resource = "com/example/obd2linkbackend/trip/mapper/TripMapper.xml";
        try (var input = getClass().getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            new XMLMapperBuilder(input, configuration, resource, configuration.getSqlFragments()).parse();
        }

        var statement = configuration.getMappedStatement(TripMapper.class.getName() + ".getTripTelemetry");
        var params = new HashMap<String, Object>(Map.of("userId", 7, "tripId", UUID.randomUUID(), "limit", 21));
        String first = normalize(statement.getBoundSql(params).getSql());
        assertTrue(first.contains("ON t.trip_id = s.trip_id AND t.device_id = s.device_id"));
        assertTrue(first.contains("WHERE t.trip_id = ? AND d.user_id = ? AND t.deleted_at IS NULL"));
        assertTrue(first.endsWith("ORDER BY s.sequence ASC LIMIT ?"));
        assertFalse(first.contains("s.sequence >"));

        params.put("afterSequence", 0L);
        String next = normalize(statement.getBoundSql(params).getSql());
        assertTrue(next.endsWith("AND s.sequence > ? ORDER BY s.sequence ASC LIMIT ?"));
    }
}
