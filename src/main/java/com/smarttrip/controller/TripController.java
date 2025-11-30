package com.smarttrip.controller;



import com.smarttrip.agent.MCPIntegratedAgent;
import com.smarttrip.agent.SmartTripAgent;
import com.smarttrip.dto.TripRequest;
import com.smarttrip.dto.TripResponse;
import com.smarttrip.model.Trip;
import com.smarttrip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/trips")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8900")
public class TripController {

    private final SmartTripAgent agent;
    private final MCPIntegratedAgent mcpAgent;
    private final TripService tripService;

    /**
     * Plan trip using STANDARD tools
     */
    @PostMapping("/plan")
    public ResponseEntity<TripResponse> planTrip(@Valid @RequestBody TripRequest request) {
        log.info("📝 Received trip planning request (STANDARD MODE): {}", request);

        try {
            TripResponse response = agent.planTrip(request);

            if (request.getUserId() != null) {
                tripService.saveTripFromResponse(response, request.getUserId());
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error planning trip", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Plan trip using MCP protocol ⭐ NOUVEAU
     */
    @PostMapping("/plan-mcp")
    public ResponseEntity<TripResponse> planTripViaMCP(@Valid @RequestBody TripRequest request) {
        log.info("🚀 Received trip planning request (MCP MODE): {}", request);

        try {
            TripResponse response = mcpAgent.planTripViaMCP(request);

            if (request.getUserId() != null) {
                tripService.saveTripFromResponse(response, request.getUserId());
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error planning trip via MCP", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/save")
    public ResponseEntity<Trip> saveTrip(@RequestBody Trip trip) {
        log.info("💾 Saving trip: {}", trip.getDestination());
        Trip savedTrip = tripService.saveTrip(trip);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTrip);
    }

    @PostMapping("/save-from-response")
    public ResponseEntity<Trip> saveTripFromResponse(
            @RequestBody TripResponse response,
            @RequestParam Long userId) {
        log.info("💾 Saving trip from response for user {}", userId);
        Trip savedTrip = tripService.saveTripFromResponse(response, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTrip);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Trip>> getUserTrips(@PathVariable Long userId) {
        log.info("📋 Fetching trips for user: {}", userId);
        List<Trip> trips = tripService.getTripsByUserId(userId);
        return ResponseEntity.ok(trips);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Trip> getTripById(@PathVariable Long id) {
        log.info("🔍 Fetching trip: {}", id);
        return tripService.getTripById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Trip>> getTripsByStatus(@PathVariable String status) {
        log.info("🔍 Fetching trips by status: {}", status);
        List<Trip> trips = tripService.getTripsByStatus(status);
        return ResponseEntity.ok(trips);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Trip> updateTripStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        log.info("🔄 Updating trip {} status to: {}", id, status);
        Trip updated = tripService.updateTripStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrip(@PathVariable Long id) {
        log.info("🗑️ Deleting trip: {}", id);
        tripService.deleteTrip(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/count")
    public ResponseEntity<Long> countUserTrips(@PathVariable Long userId) {
        long count = tripService.countTripsByUser(userId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Trip>> getAllTrips() {
        log.info("📋 Fetching all trips");
        List<Trip> trips = tripService.getAllTrips();
        return ResponseEntity.ok(trips);
    }
}