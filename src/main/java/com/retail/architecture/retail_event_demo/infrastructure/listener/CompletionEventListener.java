package com.retail.architecture.retail_event_demo.infrastructure.listener;

import com.retail.architecture.retail_event_demo.application.usecase.CompleteOrderUseCase;
import com.retail.architecture.retail_event_demo.domain.event.PaymentConfirmed;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CompletionEventListener {

    private final CompleteOrderUseCase completeOrderUseCase;

    @Async
    @EventListener
    public void onPaymentConfirmed(PaymentConfirmed event) {
        completeOrderUseCase.execute(event.orderId());
    }
}
