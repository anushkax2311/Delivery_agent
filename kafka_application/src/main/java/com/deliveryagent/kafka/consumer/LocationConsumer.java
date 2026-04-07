package com.deliveryagent.kafka.consumer;

import com.deliveryagent.kafka.config.KafkaTopics;
import com.deliveryagent.kafka.model.DeliveryLocation;
import com.deliveryagent.kafka.repository.DeliveryLocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationConsumer {

    private final DeliveryLocationRepository repository;

    /**
     * Consumes location updates from the delivery-location topic,
     * persists them and forwards to notification/analytics as needed.
     */
    @KafkaListener(
            topics = KafkaTopics.DELIVERY_LOCATION,
            groupId = KafkaTopics.CONSUMER_GROUP_TRACKING,
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeLocationUpdate(
            @Payload DeliveryLocation location,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("📍 Received location update — agent={} order={} lat={} lon={} " +
                 "partition={} offset={}",
                location.getDeliveryAgentId(), location.getOrderId(),
                location.getLatitude(), location.getLongitude(),
                partition, offset);

        try {
            repository.save(location);
            log.info("💾 Persisted location for order [{}]", location.getOrderId());

            // Trigger notification if delivery is complete
            if ("DELIVERED".equalsIgnoreCase(location.getStatus())) {
                log.info("🎉 Order [{}] marked as DELIVERED", location.getOrderId());
            }
        } catch (Exception e) {
            log.error("❌ Error processing location update for agent [{}]: {}",
                    location.getDeliveryAgentId(), e.getMessage(), e);
        }
    }

    /**
     * Consumes notification events (e.g., status change alerts).
     */
    @KafkaListener(
            topics = KafkaTopics.DELIVERY_NOTIFICATIONS,
            groupId = KafkaTopics.CONSUMER_GROUP_TRACKING
    )
    public void consumeNotification(@Payload DeliveryLocation location) {
        log.info("🔔 Notification consumed — order={} status={}",
                location.getOrderId(), location.getStatus());
        // TODO: integrate with push notification / email service
    }

    /**
     * Consumes analytics events for aggregation / reporting.
     */
    @KafkaListener(
            topics = KafkaTopics.LOCATION_ANALYTICS,
            groupId = KafkaTopics.CONSUMER_GROUP_ANALYTICS
    )
    public void consumeAnalyticsEvent(@Payload DeliveryLocation location) {
        log.debug("📊 Analytics event consumed for agent [{}]",
                location.getDeliveryAgentId());
        // TODO: forward to data warehouse / metrics pipeline
    }
}
