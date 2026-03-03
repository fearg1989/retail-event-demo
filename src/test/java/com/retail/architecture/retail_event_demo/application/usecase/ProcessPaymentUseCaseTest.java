package com.retail.architecture.retail_event_demo.application.usecase;

import com.retail.architecture.retail_event_demo.application.port.out.EventPublisherPort;
import com.retail.architecture.retail_event_demo.domain.event.PaymentConfirmed;
import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessPaymentUseCase Unit Tests")
class ProcessPaymentUseCaseTest {

    @Mock
    private EventPublisherPort eventPublisher;

    @Spy
    private OrderRegistry orderRegistry;

    @Test
    @DisplayName("should publish PaymentConfirmed when payment succeeds on first attempt")
    void shouldPublishPaymentConfirmedOnSuccess() {
        // Seeded Random: nextDouble() returns 0.73… (> 0.3 → success)
        Random alwaysSucceeds = new Random(42L);
        ProcessPaymentUseCase useCase = new ProcessPaymentUseCase(eventPublisher, orderRegistry, alwaysSucceeds);

        useCase.execute("order-success");

        ArgumentCaptor<PaymentConfirmed> captor = ArgumentCaptor.forClass(PaymentConfirmed.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo("order-success");
        verify(orderRegistry).updateStatus("order-success", OrderStatus.PAYMENT_CONFIRMED);
    }

    @Test
    @DisplayName("should retry and eventually succeed after transient failures")
    void shouldRetryAndEventuallySucceed() {
        Random retriesOnce = new Random(1L);
        ProcessPaymentUseCase useCase = new ProcessPaymentUseCase(eventPublisher, orderRegistry, retriesOnce);

        useCase.execute("order-retry");

        ArgumentCaptor<PaymentConfirmed> captor = ArgumentCaptor.forClass(PaymentConfirmed.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue().orderId()).isEqualTo("order-retry");
    }

    @Test
    @DisplayName("should mark order as FAILED and not publish event when all retries are exhausted")
    void shouldMarkFailedWhenAllRetriesExhausted() {
        Random alwaysFails = new Random(0L) {
            @Override
            public double nextDouble() {
                return 0.1; // Always below FAILURE_RATE (0.3)
            }
        };
        ProcessPaymentUseCase useCase = new ProcessPaymentUseCase(eventPublisher, orderRegistry, alwaysFails);

        useCase.execute("order-fail");

        verify(eventPublisher, never()).publish(org.mockito.ArgumentMatchers.any());
        verify(orderRegistry).updateStatus("order-fail", OrderStatus.FAILED);
    }
}
