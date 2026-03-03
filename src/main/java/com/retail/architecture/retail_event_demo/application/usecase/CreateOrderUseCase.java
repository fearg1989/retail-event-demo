package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.OrderCreated;
import com.retail.architecture.retail_event_demo.domain.model.Order;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final EventPublisherPort eventPublisher;
    private final OrderRegistry orderRegistry;

    public Order execute() {
        String orderId = UUID.randomUUID().toString().substring(0, 8);
        Order order = new Order(orderId, OrderStatus.CREATED);

        orderRegistry.register(orderId);
        log.info("[ORDER] Order created: {} | Thread: {}", orderId, Thread.currentThread());
        eventPublisher.publish(new OrderCreated(orderId));

        return order;
    }
}
