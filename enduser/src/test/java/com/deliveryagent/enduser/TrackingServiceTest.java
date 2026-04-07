package com.deliveryagent.enduser;

import com.deliveryagent.enduser.model.DeliveryLocation;
import com.deliveryagent.enduser.model.EtaResponse;
import com.deliveryagent.enduser.service.EtaCalculator;
import com.deliveryagent.enduser.service.LocationStore;
import com.deliveryagent.enduser.service.TrackingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TrackingServiceTest {

    @Mock
    private LocationStore locationStore;

    @Mock
    private EtaCalculator etaCalculator;

    @InjectMocks
    private TrackingService trackingService;

    private DeliveryLocation sampleLocation;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleLocation = DeliveryLocation.builder()
                .deliveryAgentId("agent-001")
                .orderId("order-100")
                .latitude(28.7041)
                .longitude(77.1025)
                .status("IN_TRANSIT")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @Test
    void processLocation_shouldSaveAndReturnLocation() {
        doNothing().when(locationStore).save(any());

        DeliveryLocation result = trackingService.processLocation(sampleLocation);

        assertNotNull(result);
        assertEquals("order-100", result.getOrderId());
        verify(locationStore, times(1)).save(sampleLocation);
    }

    @Test
    void getLatestLocation_shouldReturnLocationWhenFound() {
        when(locationStore.getLatestForOrder("order-100"))
                .thenReturn(Optional.of(sampleLocation));

        DeliveryLocation result = trackingService.getLatestLocation("order-100");

        assertNotNull(result);
        assertEquals("agent-001", result.getDeliveryAgentId());
    }

    @Test
    void getLatestLocation_shouldThrowWhenNotFound() {
        when(locationStore.getLatestForOrder("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> trackingService.getLatestLocation("unknown"));
    }

    @Test
    void getEta_shouldReturnCorrectEtaResponse() {
        when(locationStore.getLatestForOrder("order-100"))
                .thenReturn(Optional.of(sampleLocation));
        when(etaCalculator.distanceKm(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(5.0);
        when(etaCalculator.estimatedMinutes(5.0)).thenReturn(10L);

        EtaResponse eta = trackingService.getEta("order-100");

        assertNotNull(eta);
        assertEquals("order-100", eta.getOrderId());
        assertEquals(10L, eta.getEstimatedMinutes());
        assertEquals(5.0, eta.getDistanceKm());
        assertNotNull(eta.getEstimatedArrival());
    }
}
