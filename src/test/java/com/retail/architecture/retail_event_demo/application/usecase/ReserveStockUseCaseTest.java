package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.StockReserved;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReserveStockUseCase Unit Tests")
class ReserveStockUseCaseTest {

    @Mock
    private EventPublisherPort eventPublisher;

    @Spy
    private OrderRegistry orderRegistry;

    @InjectMocks
    private ReserveStockUseCase reserveStockUseCase;

    @Test
    @DisplayName("should publish StockReserved event after reserving stock")
    void shouldPublishStockReservedEvent() {
        String orderId = "test-001";

        reserveStockUseCase.execute(orderId);

        ArgumentCaptor<StockReserved> captor = ArgumentCaptor.forClass(StockReserved.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("should update registry status to STOCK_RESERVED")
    void shouldUpdateRegistryStatus() {
        reserveStockUseCase.execute("test-001");

        verify(orderRegistry).updateStatus("test-001", OrderStatus.STOCK_RESERVED);
    }
}
