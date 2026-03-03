package com.retail.architecture.retail_event_demo.infrastructure.listener;

import com.retail.architecture.retail_event_demo.application.usecase.ProcessPaymentUseCase;
import com.retail.architecture.retail_event_demo.domain.event.StockReserved;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final ProcessPaymentUseCase processPaymentUseCase;

    @Async
    @EventListener
    public void onStockReserved(StockReserved event) {
        processPaymentUseCase.execute(event.orderId());
    }
}
