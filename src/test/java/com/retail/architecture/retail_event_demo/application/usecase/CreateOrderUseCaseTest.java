package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.OrderCreated;
import com.retail.architecture.retail_event_demo.domain.model.Order;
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
@DisplayName("CreateOrderUseCase Unit Tests")
class CreateOrderUseCaseTest {

    @Mock
    private EventPublisherPort eventPublisher;

    @Spy
    private OrderRegistry orderRegistry;

    @InjectMocks
    private CreateOrderUseCase createOrderUseCase;

    @Test
    @DisplayName("should create an order with CREATED status")
    void shouldCreateOrderWithCreatedStatus() {
        Order order = createOrderUseCase.execute();

        assertThat(order).isNotNull();
        assertThat(order.orderId()).isNotBlank();
        assertThat(order.status()).isEqualTo(OrderStatus.CREATED);
    }

    @Test
    @DisplayName("should publish OrderCreated event with correct orderId")
    void shouldPublishOrderCreatedEvent() {
        Order order = createOrderUseCase.execute();

        ArgumentCaptor<OrderCreated> captor = ArgumentCaptor.forClass(OrderCreated.class);
        verify(eventPublisher).publish(captor.capture());

        assertThat(captor.getValue().orderId()).isEqualTo(order.orderId());
    }

    @Test
    @DisplayName("should register order in the registry before publishing")
    void shouldRegisterOrderInRegistry() {
        Order order = createOrderUseCase.execute();

        verify(orderRegistry).register(order.orderId());
    }
}
