package com.retail.architecture.retail_event_demo.application.port.out;

/**
 * Outbound port for publishing domain events.
 * The application layer depends on this abstraction,
 * while the infrastructure layer provides the Spring-based implementation.
 */
public interface EventPublisherPort {

    void publish(Object event);
}
