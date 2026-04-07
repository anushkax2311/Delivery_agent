package com.deliveryagent.kafka.producer;

import com.deliveryagent.kafka.config.KafkaTopics;
import com.deliveryagent.kafka.model.DeliveryLocation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationProducer {

    private final KafkaTemplate<String, DeliveryLocation> kafkaTemplate;

    /**
     * Publishes a location update to the delivery-location topic.
     * The deliveryAgentId is used as the message key so all events
     * for a given agent land on the same partition (ordering guarantee).
     */
    public void publishLocationUpdate(DeliveryLocation location) {
        String key = location.getDeliveryAgentId();

        CompletableFuture<SendResult<String, DeliveryLocation>> future =
                kafkaTemplate.send(KafkaTopics.DELIVERY_LOCATION, key, location);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("✅ Published location for agent [{}] order [{}] → topic={} partition={} offset={}",
                        location.getDeliveryAgentId(),
                        location.getOrderId(),
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                log.error("❌ Failed to publish location for agent [{}]: {}",
                        location.getDeliveryAgentId(), ex.getMessage(), ex);
            }
        });
    }

    /**
     * Publishes a notification event (e.g., ORDER_DELIVERED).
     */
    public void publishNotification(DeliveryLocation location) {
        kafkaTemplate.send(KafkaTopics.DELIVERY_NOTIFICATIONS,
                location.getOrderId(), location);
        log.info("📣 Notification sent for order [{}] status [{}]",
                location.getOrderId(), location.getStatus());
    }

    /**
     * Publishes to the analytics topic for downstream processing.
     */
    public void publishAnalyticsEvent(DeliveryLocation location) {
        kafkaTemplate.send(KafkaTopics.LOCATION_ANALYTICS,
                location.getDeliveryAgentId(), location);
        log.debug("📊 Analytics event sent for agent [{}]", location.getDeliveryAgentId());
    }
}
