package com.smarttrip.service;




import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarttrip.dto.TripResponse;
import com.smarttrip.model.Trip;
import com.smarttrip.model.User;
import com.smarttrip.repository.TripRepository;
import com.smarttrip.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public Trip saveTrip(Trip trip) {
        log.info("💾 Saving trip to {}", trip.getDestination());
        return tripRepository.save(trip);
    }

    @Transactional
    public Trip saveTripFromResponse(TripResponse response, Long userId) {
        log.info("💾 Converting TripResponse to Trip entity for user {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        Trip trip = new Trip();
        trip.setDestination(response.getDestination());
        trip.setStyle(response.getStyle());
        trip.setDays(response.getDays());
        trip.setBudget(response.getEstimatedBudget());
        trip.setStatus("planned");
        trip.setUser(user);

        try {
            trip.setItinerary(objectMapper.writeValueAsString(response.getItinerary()));
            trip.setWeatherInfo(objectMapper.writeValueAsString(response.getWeatherInfo()));
            trip.setBudgetBreakdown(objectMapper.writeValueAsString(response.getBudgetBreakdown()));
        } catch (Exception e) {
            log.error("Error converting trip data to JSON", e);
        }

        return tripRepository.save(trip);
    }

    public List<Trip> getTripsByUserId(Long userId) {
        log.info("📋 Fetching trips for user {}", userId);
        return tripRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Trip> getTripsByStatus(String status) {
        return tripRepository.findByStatus(status);
    }

    public Optional<Trip> getTripById(Long id) {
        return tripRepository.findById(id);
    }

    @Transactional
    public void deleteTrip(Long id) {
        log.info("🗑️ Deleting trip {}", id);
        tripRepository.deleteById(id);
    }

    @Transactional
    public Trip updateTripStatus(Long tripId, String newStatus) {
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found with id: " + tripId));
        trip.setStatus(newStatus);
        return tripRepository.save(trip);
    }

    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    public long countTripsByUser(Long userId) {
        return tripRepository.countByUserId(userId);
    }
}