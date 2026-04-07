package com.deliveryagent.enduser.consumer;

import com.deliveryagent.enduser.config.KafkaTopics;
import com.deliveryagent.enduser.model.DeliveryLocation;
import com.deliveryagent.enduser.service.TrackingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EndUserLocationConsumer {

    private final TrackingService trackingService;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Consumes location updates from Kafka and immediately pushes them
     * to any WebSocket subscribers watching that order.
     *
     * WebSocket destination pattern: /topic/tracking/{orderId}
     */
    @KafkaListener(
            topics = KafkaTopics.DELIVERY_LOCATION,
            groupId = KafkaTopics.CONSUMER_GROUP_ENDUSER,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onLocationUpdate(DeliveryLocation location) {
        log.info("📨 EndUser received location — order={} agent={} ({}, {})",
                location.getOrderId(),
                location.getDeliveryAgentId(),
                location.getLatitude(),
                location.getLongitude());

        // Persist to in-memory store
        trackingService.processLocation(location);

        // Push to WebSocket topic so browser clients get it instantly
        String destination = "/topic/tracking/" + location.getOrderId();
        messagingTemplate.convertAndSend(destination, location);
        log.debug("📡 Pushed to WebSocket [{}]", destination);
    }

    /**
     * Consumes delivery notification events (e.g., ORDER_DELIVERED).
     * Pushes a notification to subscribers of /topic/notifications/{orderId}.
     */
    @KafkaListener(
            topics = KafkaTopics.DELIVERY_NOTIFICATIONS,
            groupId = KafkaTopics.CONSUMER_GROUP_ENDUSER
    )
    public void onDeliveryNotification(DeliveryLocation location) {
        log.info("🔔 Delivery notification — order={} status={}",
                location.getOrderId(), location.getStatus());

        String destination = "/topic/notifications/" + location.getOrderId();
        messagingTemplate.convertAndSend(destination, location);
    }
}
