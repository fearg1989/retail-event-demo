package com.retail.architecture.retail_event_demo.controller;

import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import com.retail.architecture.retail_event_demo.infrastructure.registry.OrderRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Inbound adapter — exposes in-memory order state for observability.
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderQueryController {

    private final OrderRegistry orderRegistry;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getOrdersSummary() {
        long total = orderRegistry.getTotalRegistered();
        long completed = orderRegistry.countByStatus(OrderStatus.COMPLETED);
        long failed = orderRegistry.countByStatus(OrderStatus.FAILED);
        long inProgress = orderRegistry.countInProgress();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("total", total);
        summary.put("completed", completed);
        summary.put("failed", failed);
        summary.put("inProgress", inProgress);
        summary.put("avgProcessingTimeMs", orderRegistry.calculateAvgProcessingTimeMs());

        return ResponseEntity.ok(summary);
    }
}
