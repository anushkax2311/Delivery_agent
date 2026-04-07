package com.deliveryagent.enduser.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Mirror of the kafka_application DeliveryLocation model.
 * Deserialized from Kafka JSON messages.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryLocation {

    private Long id;
    private String deliveryAgentId;
    private String orderId;
    private Double latitude;
    private Double longitude;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
}
