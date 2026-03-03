package com.retail.architecture.retail_event_demo.controller;

import com.retail.architecture.retail_event_demo.application.usecase.CreateOrderUseCase;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

/**
 * Inbound adapter — REST controller that triggers the Black Friday simulation.
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class SimulationController {

    private static final int CONCURRENT_ORDERS = 20;
    private static final long AWAIT_TIMEOUT_SECONDS = 30;

    private final CreateOrderUseCase createOrderUseCase;
    private final OrderRegistry orderRegistry;

    @PostMapping("/simulate")
    public ResponseEntity<Map<String, Object>> simulate() throws InterruptedException {
        log.info("[SIMULATION] 🚀 Starting Black Friday simulation with {} concurrent orders", CONCURRENT_ORDERS);

        orderRegistry.reset();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            IntStream.rangeClosed(1, CONCURRENT_ORDERS)
                    .forEach(i -> executor.submit(() -> {
                        log.info("[SIMULATION] Launching order #{}", i);
                        createOrderUseCase.execute();
                    }));
        }

        // Wait for the async event chain to complete
        waitForSimulationToSettle();

        printAsciiDashboard();

        long total = orderRegistry.getTotalRegistered();
        long completed = orderRegistry
                .countByStatus(com.retail.architecture.retail_event_demo.domain.model.OrderStatus.COMPLETED);
        long failed = orderRegistry
                .countByStatus(com.retail.architecture.retail_event_demo.domain.model.OrderStatus.FAILED);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "simulation_completed");
        response.put("total", total);
        response.put("completed", completed);
        response.put("failed", failed);
        response.put("avgProcessingTimeMs", orderRegistry.calculateAvgProcessingTimeMs());
        response.put("tip", "Check GET /orders for live state | /actuator/metrics for JVM metrics");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    /**
     * Polls the registry until all orders are settled (completed or failed),
     * or until the timeout is reached.
     */
    private void waitForSimulationToSettle() throws InterruptedException {
        long deadline = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(AWAIT_TIMEOUT_SECONDS);
        while (System.currentTimeMillis() < deadline) {
            long inProgress = orderRegistry.countInProgress();
            if (inProgress == 0)
                break;
            log.debug("[SIMULATION] Waiting — {} orders still in progress", inProgress);
            Thread.sleep(100);
        }
    }

    private void printAsciiDashboard() {
        long total = orderRegistry.getTotalRegistered();
        long completed = orderRegistry
                .countByStatus(com.retail.architecture.retail_event_demo.domain.model.OrderStatus.COMPLETED);
        long failed = orderRegistry
                .countByStatus(com.retail.architecture.retail_event_demo.domain.model.OrderStatus.FAILED);
        long avgMs = orderRegistry.calculateAvgProcessingTimeMs();

        String line = "=".repeat(34);
        log.info(
                "\n{}\n   SIMULATION SUMMARY\n{}\n   Total Orders    : {}\n   Completed ✅    : {}\n   Failed ❌       : {}\n   Avg Time        : {}ms\n{}",
                line, line, total, completed, failed, avgMs, line);
    }
}
