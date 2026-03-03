package com.retail.architecture.retail_event_demo.domain.model;

public record Order(String orderId, OrderStatus status) {

    public Order withStatus(OrderStatus newStatus) {
        return new Order(this.orderId, newStatus);
    }
}
