package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.OrderCompleted;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CompleteOrderUseCase {

    private final EventPublisherPort eventPublisher;
    private final OrderRegistry orderRegistry;

    public void execute(String orderId) {
        orderRegistry.updateStatus(orderId, OrderStatus.COMPLETED);
        log.info("[ORDER] ✅ Order completed: {} | Thread: {}", orderId, Thread.currentThread());
        eventPublisher.publish(new OrderCompleted(orderId));
    }
}
