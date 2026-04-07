package com.deliveryagent.enduser.controller;

import com.deliveryagent.enduser.model.ApiResponse;
import com.deliveryagent.enduser.model.DeliveryLocation;
import com.deliveryagent.enduser.model.EtaResponse;
import com.deliveryagent.enduser.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/delivery")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;

    /**
     * GET /api/delivery/{orderId}/location
     * Returns the most recent location for the given order.
     */
    @GetMapping("/{orderId}/location")
    public ResponseEntity<ApiResponse<DeliveryLocation>> getLocation(
            @PathVariable String orderId) {

        DeliveryLocation location = trackingService.getLatestLocation(orderId);
        return ResponseEntity.ok(
                ApiResponse.ok("Latest location retrieved for order: " + orderId, location));
    }

    /**
     * GET /api/delivery/{orderId}/eta
     * Returns estimated time of arrival for the given order.
     */
    @GetMapping("/{orderId}/eta")
    public ResponseEntity<ApiResponse<EtaResponse>> getEta(
            @PathVariable String orderId) {

        EtaResponse eta = trackingService.getEta(orderId);
        return ResponseEntity.ok(
                ApiResponse.ok("ETA calculated for order: " + orderId, eta));
    }

    /**
     * GET /api/delivery/agent/{agentId}/history
     * Returns the full location trail for a delivery agent.
     */
    @GetMapping("/agent/{agentId}/history")
    public ResponseEntity<ApiResponse<List<DeliveryLocation>>> getAgentHistory(
            @PathVariable String agentId) {

        List<DeliveryLocation> history = trackingService.getAgentHistory(agentId);
        return ResponseEntity.ok(
                ApiResponse.ok("History retrieved for agent: " + agentId, history));
    }

    /**
     * GET /api/delivery/active
     * Returns the latest location snapshot for every active delivery.
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Collection<DeliveryLocation>>> getAllActive() {
        Collection<DeliveryLocation> all = trackingService.getAllActiveLocations();
        return ResponseEntity.ok(
                ApiResponse.ok("All active delivery locations", all));
    }
}
