package com.retail.architecture.retail_event_demo.infrastructure.listener;

import com.retail.architecture.retail_event_demo.application.usecase.ReserveStockUseCase;
import com.retail.architecture.retail_event_demo.domain.event.OrderCreated;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockEventListener {

    private final ReserveStockUseCase reserveStockUseCase;

    @Async
    @EventListener
    public void onOrderCreated(OrderCreated event) {
        reserveStockUseCase.execute(event.orderId());
    }
}
