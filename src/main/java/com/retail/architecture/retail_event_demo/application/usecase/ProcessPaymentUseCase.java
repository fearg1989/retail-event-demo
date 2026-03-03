package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.PaymentConfirmed;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Slf4j
@Service
public class ProcessPaymentUseCase {

    private static final int MAX_RETRIES = 3;
    private static final double FAILURE_RATE = 0.3;
    private static final long PAYMENT_DELAY_MS = 200;

    private final EventPublisherPort eventPublisher;
    private final OrderRegistry orderRegistry;
    private final Random random;

    @Autowired
    public ProcessPaymentUseCase(EventPublisherPort eventPublisher, OrderRegistry orderRegistry) {
        this(eventPublisher, orderRegistry, new Random());
    }

    public ProcessPaymentUseCase(EventPublisherPort eventPublisher, OrderRegistry orderRegistry, Random random) {
        this.eventPublisher = eventPublisher;
        this.orderRegistry = orderRegistry;
        this.random = random;
    }

    public void execute(String orderId) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                Thread.sleep(PAYMENT_DELAY_MS);

                if (random.nextDouble() < FAILURE_RATE) {
                    log.warn("[PAYMENT] Payment failed for order: {} (attempt {}/{})", orderId, attempt, MAX_RETRIES);
                    if (attempt < MAX_RETRIES) {
                        log.info("[RETRY] Retrying payment for order: {} (attempt {}/{})", orderId, attempt + 1,
                                MAX_RETRIES);
                    }
                    continue;
                }

                log.info("[PAYMENT] Payment confirmed for order: {} (attempt {}/{}) | Thread: {}",
                        orderId, attempt, MAX_RETRIES, Thread.currentThread());
                orderRegistry.updateStatus(orderId, OrderStatus.PAYMENT_CONFIRMED);
                eventPublisher.publish(new PaymentConfirmed(orderId));
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("[PAYMENT] Payment processing interrupted for order: {}", orderId);
                return;
            }
        }

        log.error("[PAYMENT] Payment permanently failed after {} retries for order: {}", MAX_RETRIES, orderId);
        orderRegistry.updateStatus(orderId, OrderStatus.FAILED);
    }
}
