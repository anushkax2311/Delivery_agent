package com.deliveryagent.enduser.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EtaResponse {

    private String orderId;
    private String deliveryAgentId;
    private Double currentLatitude;
    private Double currentLongitude;
    private String status;
    private long estimatedMinutes;
    private LocalDateTime estimatedArrival;
    private double distanceKm;
    private LocalDateTime lastUpdated;
}
