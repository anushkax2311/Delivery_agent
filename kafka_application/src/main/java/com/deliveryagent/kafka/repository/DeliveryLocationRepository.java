package com.deliveryagent.kafka.repository;

import com.deliveryagent.kafka.model.DeliveryLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryLocationRepository extends JpaRepository<DeliveryLocation, Long> {

    /** All location history for an agent, newest first */
    List<DeliveryLocation> findByDeliveryAgentIdOrderByTimestampDesc(String deliveryAgentId);

    /** Most recent location for a specific order */
    Optional<DeliveryLocation> findTopByOrderIdOrderByTimestampDesc(String orderId);

    /** Full history for an order */
    List<DeliveryLocation> findByOrderIdOrderByTimestampAsc(String orderId);

    /** Latest location per agent across all active deliveries */
    @Query("SELECT d FROM DeliveryLocation d WHERE d.timestamp = " +
           "(SELECT MAX(d2.timestamp) FROM DeliveryLocation d2 " +
           "WHERE d2.deliveryAgentId = d.deliveryAgentId)")
    List<DeliveryLocation> findLatestLocationForAllAgents();
}
