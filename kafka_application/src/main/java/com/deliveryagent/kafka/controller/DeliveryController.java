package com.deliveryagent.kafka.controller;

import com.deliveryagent.kafka.model.ApiResponse;
import com.deliveryagent.kafka.model.DeliveryLocation;
import com.deliveryagent.kafka.model.LocationUpdateRequest;
import com.deliveryagent.kafka.service.LocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class DeliveryController {

    private final LocationService locationService;

    /**
     * POST /api/delivery/location
     * Delivery agent publishes its current location.
     */
    @PostMapping("/location")
    public ResponseEntity<ApiResponse<DeliveryLocation>> updateLocation(
            @Valid @RequestBody LocationUpdateRequest request) {

        log.info("📡 Incoming location update from agent [{}] for order [{}]",
                request.getDeliveryAgentId(), request.getOrderId());

        DeliveryLocation location = locationService.updateLocation(request);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(ApiResponse.ok("Location update published successfully", location));
    }

    /**
     * GET /api/delivery/{agentId}/history
     * Retrieve full location history for a delivery agent.
     */
    @GetMapping("/{agentId}/history")
    public ResponseEntity<ApiResponse<List<DeliveryLocation>>> getAgentHistory(
            @PathVariable String agentId) {

        List<DeliveryLocation> history = locationService.getAgentHistory(agentId);
        return ResponseEntity.ok(
                ApiResponse.ok("Location history retrieved for agent: " + agentId, history));
    }

    /**
     * GET /api/delivery/order/{orderId}/location
     * Fetch the most recent location for a given order (used by end-user service).
     */
    @GetMapping("/order/{orderId}/location")
    public ResponseEntity<ApiResponse<DeliveryLocation>> getOrderLocation(
            @PathVariable String orderId) {

        DeliveryLocation location = locationService.getLatestLocationForOrder(orderId);
        return ResponseEntity.ok(ApiResponse.ok("Latest location retrieved", location));
    }

    /**
     * GET /api/delivery/order/{orderId}/route
     * Returns the full route of an order (for replay / map display).
     */
    @GetMapping("/order/{orderId}/route")
    public ResponseEntity<ApiResponse<List<DeliveryLocation>>> getOrderRoute(
            @PathVariable String orderId) {

        List<DeliveryLocation> route = locationService.getOrderRoute(orderId);
        return ResponseEntity.ok(ApiResponse.ok("Route retrieved for order: " + orderId, route));
    }

    /**
     * GET /api/delivery/agents/locations
     * Returns latest location for every active agent.
     */
    @GetMapping("/agents/locations")
    public ResponseEntity<ApiResponse<List<DeliveryLocation>>> getAllAgentLocations() {
        List<DeliveryLocation> locations = locationService.getAllAgentLocations();
        return ResponseEntity.ok(
                ApiResponse.ok("All agent locations retrieved", locations));
    }
}
