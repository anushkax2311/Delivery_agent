package com.deliveryagent.kafka.service;

import com.deliveryagent.kafka.model.DeliveryLocation;
import com.deliveryagent.kafka.model.LocationUpdateRequest;
import com.deliveryagent.kafka.producer.LocationProducer;
import com.deliveryagent.kafka.repository.DeliveryLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationProducer locationProducer;
    private final DeliveryLocationRepository repository;

    /**
     * Validates the request, builds the domain object, and publishes
     * to all relevant Kafka topics.
     */
    public DeliveryLocation updateLocation(LocationUpdateRequest request) {
        DeliveryLocation location = DeliveryLocation.builder()
                .deliveryAgentId(request.getDeliveryAgentId())
                .orderId(request.getOrderId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status(request.getStatus() != null ? request.getStatus() : "IN_TRANSIT")
                .timestamp(LocalDateTime.now())
                .build();

        // Publish to main tracking topic
        locationProducer.publishLocationUpdate(location);

        // Publish to analytics topic
        locationProducer.publishAnalyticsEvent(location);

        // If order is delivered, fire a notification event too
        if ("DELIVERED".equalsIgnoreCase(location.getStatus())) {
            locationProducer.publishNotification(location);
        }

        log.info("Location update dispatched for agent [{}]", location.getDeliveryAgentId());
        return location;
    }

    /**
     * Returns full location history for a delivery agent (newest first).
     */
    public List<DeliveryLocation> getAgentHistory(String agentId) {
        return repository.findByDeliveryAgentIdOrderByTimestampDesc(agentId);
    }

    /**
     * Returns the most recent location for a given order.
     */
    public DeliveryLocation getLatestLocationForOrder(String orderId) {
        return repository.findTopByOrderIdOrderByTimestampDesc(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "No location data found for order: " + orderId));
    }

    /**
     * Returns all location points for an order (for route replay).
     */
    public List<DeliveryLocation> getOrderRoute(String orderId) {
        return repository.findByOrderIdOrderByTimestampAsc(orderId);
    }

    /**
     * Returns latest location snapshot for every active agent.
     */
    public List<DeliveryLocation> getAllAgentLocations() {
        return repository.findLatestLocationForAllAgents();
    }
}
