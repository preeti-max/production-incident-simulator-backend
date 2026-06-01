package com.simulator.event;

import com.simulator.model.MetricsSnapshot;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class MetricsGeneratedEvent extends ApplicationEvent {
    private final MetricsSnapshot metricsSnapshot;

    public MetricsGeneratedEvent(Object source, MetricsSnapshot metricsSnapshot) {
        super(source);
        this.metricsSnapshot = metricsSnapshot;
    }
}
