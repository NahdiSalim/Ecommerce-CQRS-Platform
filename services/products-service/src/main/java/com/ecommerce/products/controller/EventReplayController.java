package com.ecommerce.products.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Event Replay Controller - View and manage event store
 * Provides access to the event sourcing event store for replay and debugging
 */
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
@Tag(name = "Event Replay", description = "Event sourcing event store management")
@CrossOrigin(origins = "*")
@Slf4j
public class EventReplayController {

    private final JdbcTemplate jdbcTemplate;

    @GetMapping("/store")
    @Operation(summary = "Get all events from event store", description = "Retrieve all events for replay and debugging")
    public ResponseEntity<List<Map<String, Object>>> getAllEvents(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "100") int limit) {
        
        String sql = "SELECT " +
                "global_index, " +
                "type, " +
                "aggregate_identifier, " +
                "sequence_number, " +
                "event_identifier, " +
                "time_stamp, " +
                "payload_type, " +
                "payload " +
                "FROM domain_event_entry " +
                "ORDER BY global_index DESC " +
                "LIMIT ? OFFSET ?";
        
        List<Map<String, Object>> events = jdbcTemplate.queryForList(sql, limit, offset);
        log.info("Retrieved {} events from event store (offset: {}, limit: {})", events.size(), offset, limit);
        
        return ResponseEntity.ok(events);
    }

    @GetMapping("/store/aggregate/{aggregateId}")
    @Operation(summary = "Get events for specific aggregate", description = "Retrieve event history for a specific aggregate instance")
    public ResponseEntity<List<Map<String, Object>>> getEventsByAggregate(@PathVariable String aggregateId) {
        
        String sql = "SELECT " +
                "global_index, " +
                "type, " +
                "aggregate_identifier, " +
                "sequence_number, " +
                "event_identifier, " +
                "time_stamp, " +
                "payload_type, " +
                "payload " +
                "FROM domain_event_entry " +
                "WHERE aggregate_identifier = ? " +
                "ORDER BY sequence_number ASC";
        
        List<Map<String, Object>> events = jdbcTemplate.queryForList(sql, aggregateId);
        log.info("Retrieved {} events for aggregate: {}", events.size(), aggregateId);
        
        return ResponseEntity.ok(events);
    }

    @GetMapping("/store/type/{eventType}")
    @Operation(summary = "Get events by type", description = "Filter events by payload type")
    public ResponseEntity<List<Map<String, Object>>> getEventsByType(
            @PathVariable String eventType,
            @RequestParam(defaultValue = "100") int limit) {
        
        String sql = "SELECT " +
                "global_index, " +
                "type, " +
                "aggregate_identifier, " +
                "sequence_number, " +
                "event_identifier, " +
                "time_stamp, " +
                "payload_type, " +
                "payload " +
                "FROM domain_event_entry " +
                "WHERE payload_type LIKE ? " +
                "ORDER BY global_index DESC " +
                "LIMIT ?";
        
        List<Map<String, Object>> events = jdbcTemplate.queryForList(sql, "%" + eventType + "%", limit);
        log.info("Retrieved {} events of type: {}", events.size(), eventType);
        
        return ResponseEntity.ok(events);
    }

    @GetMapping("/store/stats")
    @Operation(summary = "Get event store statistics", description = "Get counts and stats about the event store")
    public ResponseEntity<Map<String, Object>> getEventStoreStats() {
        
        String totalSql = "SELECT COUNT(*) FROM domain_event_entry";
        Integer totalEvents = jdbcTemplate.queryForObject(totalSql, Integer.class);
        
        String typesSql = "SELECT payload_type, COUNT(*) as count FROM domain_event_entry GROUP BY payload_type";
        List<Map<String, Object>> eventsByType = jdbcTemplate.queryForList(typesSql);
        
        String aggregatesSql = "SELECT COUNT(DISTINCT aggregate_identifier) FROM domain_event_entry";
        Integer totalAggregates = jdbcTemplate.queryForObject(aggregatesSql, Integer.class);
        
        Map<String, Object> stats = Map.of(
            "totalEvents", totalEvents != null ? totalEvents : 0,
            "totalAggregates", totalAggregates != null ? totalAggregates : 0,
            "eventsByType", eventsByType,
            "timestamp", Instant.now()
        );
        
        log.info("Event store stats: {} total events, {} aggregates", totalEvents, totalAggregates);
        
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/store/recent")
    @Operation(summary = "Get recent events", description = "Get the most recent events from the event store")
    public ResponseEntity<List<Map<String, Object>>> getRecentEvents(
            @RequestParam(defaultValue = "50") int limit) {
        
        String sql = "SELECT " +
                "global_index, " +
                "type, " +
                "aggregate_identifier, " +
                "sequence_number, " +
                "event_identifier, " +
                "time_stamp, " +
                "payload_type, " +
                "payload " +
                "FROM domain_event_entry " +
                "ORDER BY time_stamp DESC " +
                "LIMIT ?";
        
        List<Map<String, Object>> events = jdbcTemplate.queryForList(sql, limit);
        log.info("Retrieved {} recent events", events.size());
        
        return ResponseEntity.ok(events);
    }
}
