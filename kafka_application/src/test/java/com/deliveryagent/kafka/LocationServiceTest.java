package com.deliveryagent.kafka;

import com.deliveryagent.kafka.model.DeliveryLocation;
import com.deliveryagent.kafka.model.LocationUpdateRequest;
import com.deliveryagent.kafka.producer.LocationProducer;
import com.deliveryagent.kafka.repository.DeliveryLocationRepository;
import com.deliveryagent.kafka.service.LocationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LocationServiceTest {

    @Mock
    private LocationProducer locationProducer;

    @Mock
    private DeliveryLocationRepository repository;

    @InjectMocks
    private LocationService locationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void updateLocation_shouldPublishLocationAndAnalyticsEvents() {
        LocationUpdateRequest request = LocationUpdateRequest.builder()
                .deliveryAgentId("agent-001")
                .orderId("order-100")
                .latitude(28.7041)
                .longitude(77.1025)
                .status("IN_TRANSIT")
                .build();

        doNothing().when(locationProducer).publishLocationUpdate(any());
        doNothing().when(locationProducer).publishAnalyticsEvent(any());

        DeliveryLocation result = locationService.updateLocation(request);

        assertNotNull(result);
        assertEquals("agent-001", result.getDeliveryAgentId());
        assertEquals("order-100", result.getOrderId());
        assertEquals(28.7041, result.getLatitude());
        assertEquals(77.1025, result.getLongitude());

        verify(locationProducer, times(1)).publishLocationUpdate(any());
        verify(locationProducer, times(1)).publishAnalyticsEvent(any());
        verify(locationProducer, never()).publishNotification(any());
    }

    @Test
    void updateLocation_whenDelivered_shouldAlsoPublishNotification() {
        LocationUpdateRequest request = LocationUpdateRequest.builder()
                .deliveryAgentId("agent-002")
                .orderId("order-200")
                .latitude(28.5355)
                .longitude(77.3910)
                .status("DELIVERED")
                .build();

        doNothing().when(locationProducer).publishLocationUpdate(any());
        doNothing().when(locationProducer).publishAnalyticsEvent(any());
        doNothing().when(locationProducer).publishNotification(any());

        locationService.updateLocation(request);

        verify(locationProducer, times(1)).publishNotification(any());
    }

    @Test
    void getLatestLocationForOrder_shouldThrowWhenNotFound() {
        when(repository.findTopByOrderIdOrderByTimestampDesc("unknown-order"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> locationService.getLatestLocationForOrder("unknown-order"));
    }

    @Test
    void getAgentHistory_shouldReturnLocationList() {
        DeliveryLocation loc = DeliveryLocation.builder()
                .deliveryAgentId("agent-001")
                .orderId("order-100")
                .latitude(28.7041)
                .longitude(77.1025)
                .timestamp(LocalDateTime.now())
                .build();

        when(repository.findByDeliveryAgentIdOrderByTimestampDesc("agent-001"))
                .thenReturn(List.of(loc));

        List<DeliveryLocation> result = locationService.getAgentHistory("agent-001");

        assertFalse(result.isEmpty());
        assertEquals("agent-001", result.get(0).getDeliveryAgentId());
    }
}
