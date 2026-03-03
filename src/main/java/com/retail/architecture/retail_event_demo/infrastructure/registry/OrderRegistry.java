package com.retail.architecture.retail_event_demo.infrastructure.registry;

import com.retail.architecture.retail_event_demo.domain.model.OrderStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * Thread-safe in-memory registry that tracks the latest status of every order
 * and per-order processing times for the ASCII dashboard.
 */
@Slf4j
@Component
public class OrderRegistry {

    private final ConcurrentHashMap<String, OrderStatus> orderStatuses = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> orderStartTimes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> orderEndTimes = new ConcurrentHashMap<>();
    private final LongAdder totalOrders = new LongAdder();

    public void register(String orderId) {
        totalOrders.increment();
        orderStatuses.put(orderId, OrderStatus.CREATED);
        orderStartTimes.put(orderId, System.currentTimeMillis());
    }

    public void updateStatus(String orderId, OrderStatus status) {
        orderStatuses.put(orderId, status);
        if (status == OrderStatus.COMPLETED || status == OrderStatus.FAILED) {
            orderEndTimes.put(orderId, System.currentTimeMillis());
        }
    }

    public Map<String, OrderStatus> getAllStatuses() {
        return Map.copyOf(orderStatuses);
    }

    public long countByStatus(OrderStatus status) {
        return orderStatuses.values().stream()
                .filter(s -> s == status)
                .count();
    }

    public long countInProgress() {
        return orderStatuses.values().stream()
                .filter(s -> s != OrderStatus.COMPLETED && s != OrderStatus.FAILED)
                .count();
    }

    public long getTotalRegistered() {
        return totalOrders.sum();
    }

    /**
     * Average processing time in ms for orders that have reached a terminal state.
     */
    public long calculateAvgProcessingTimeMs() {
        OptionalDouble avg = orderEndTimes.entrySet().stream()
                .filter(e -> orderStartTimes.containsKey(e.getKey()))
                .mapToLong(e -> e.getValue() - orderStartTimes.get(e.getKey()))
                .average();
        return avg.isPresent() ? Math.round(avg.getAsDouble()) : 0L;
    }

    public void reset() {
        orderStatuses.clear();
        orderStartTimes.clear();
        orderEndTimes.clear();
        totalOrders.reset();
    }
}
