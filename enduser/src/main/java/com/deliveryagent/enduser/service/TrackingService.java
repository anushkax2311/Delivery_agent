package com.deliveryagent.enduser.service;

import com.deliveryagent.enduser.model.DeliveryLocation;
import com.deliveryagent.enduser.model.EtaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final LocationStore locationStore;
    private final EtaCalculator etaCalculator;

    /** Destination coordinates (hardcoded for demo; pass per-request in production). */
    private static final double DEST_LAT = 28.6139;
    private static final double DEST_LON = 77.2090;

    /**
     * Persists the incoming location and returns it for WebSocket broadcast.
     */
    public DeliveryLocation processLocation(DeliveryLocation location) {
        locationStore.save(location);
        log.info("📍 Stored location for order [{}] — ({}, {})",
                location.getOrderId(), location.getLatitude(), location.getLongitude());
        return location;
    }

    /**
     * Returns the latest known location for a given order.
     */
    public DeliveryLocation getLatestLocation(String orderId) {
        return locationStore.getLatestForOrder(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "No location data found for order: " + orderId));
    }

    /**
     * Calculates ETA from the agent's current position to the destination.
     */
    public EtaResponse getEta(String orderId) {
        DeliveryLocation loc = getLatestLocation(orderId);

        double distKm = etaCalculator.distanceKm(
                loc.getLatitude(), loc.getLongitude(), DEST_LAT, DEST_LON);
        long minutes = etaCalculator.estimatedMinutes(distKm);

        return EtaResponse.builder()
                .orderId(orderId)
                .deliveryAgentId(loc.getDeliveryAgentId())
                .currentLatitude(loc.getLatitude())
                .currentLongitude(loc.getLongitude())
                .status(loc.getStatus())
                .distanceKm(Math.round(distKm * 100.0) / 100.0)
                .estimatedMinutes(minutes)
                .estimatedArrival(LocalDateTime.now().plusMinutes(minutes))
                .lastUpdated(loc.getTimestamp())
                .build();
    }

    /**
     * Returns full location history for a delivery agent.
     */
    public List<DeliveryLocation> getAgentHistory(String agentId) {
        return locationStore.getHistoryForAgent(agentId);
    }

    /**
     * Returns the latest location snapshot for every tracked order.
     */
    public Collection<DeliveryLocation> getAllActiveLocations() {
        return locationStore.getAllLatestLocations();
    }
}
