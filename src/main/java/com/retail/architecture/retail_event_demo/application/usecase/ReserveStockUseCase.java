package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.StockReserved;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReserveStockUseCase {

    private static final long STOCK_CHECK_DELAY_MS = 150;

    private final EventPublisherPort eventPublisher;
    private final OrderRegistry orderRegistry;

    public void execute(String orderId) {
        try {
            log.info("[STOCK] Reserving stock for order: {} | Thread: {}", orderId, Thread.currentThread());
            Thread.sleep(STOCK_CHECK_DELAY_MS);
            orderRegistry.updateStatus(orderId, OrderStatus.STOCK_RESERVED);
            log.info("[STOCK] Stock reserved for order: {}", orderId);
            eventPublisher.publish(new StockReserved(orderId));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("[STOCK] Stock reservation interrupted for order: {}", orderId);
        }
    }
}
