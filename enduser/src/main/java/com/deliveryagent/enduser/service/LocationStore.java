package com.deliveryagent.enduser.service;

import com.deliveryagent.enduser.model.DeliveryLocation;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe, in-memory store for the latest location per order.
 *
 * For production, replace with Redis:
 *   redisTemplate.opsForValue().set("order:" + orderId, location);
 */
@Component
public class LocationStore {

    // orderId → latest DeliveryLocation
    private final Map<String, DeliveryLocation> latestByOrder = new ConcurrentHashMap<>();

    // agentId → list of all locations (history)
    private final Map<String, List<DeliveryLocation>> historyByAgent = new ConcurrentHashMap<>();

    public void save(DeliveryLocation location) {
        latestByOrder.put(location.getOrderId(), location);
        historyByAgent
                .computeIfAbsent(location.getDeliveryAgentId(), k -> Collections.synchronizedList(new ArrayList<>()))
                .add(location);
    }

    public Optional<DeliveryLocation> getLatestForOrder(String orderId) {
        return Optional.ofNullable(latestByOrder.get(orderId));
    }

    public List<DeliveryLocation> getHistoryForAgent(String agentId) {
        return historyByAgent.getOrDefault(agentId, Collections.emptyList());
    }

    public Collection<DeliveryLocation> getAllLatestLocations() {
        return latestByOrder.values();
    }
}
