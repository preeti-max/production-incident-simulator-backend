package com.simulator.event;

import com.simulator.model.Incident;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class IncidentStateEvent extends ApplicationEvent {
    private final Incident incident;
    private final String eventType; // CREATED, RESOLVED

    public IncidentStateEvent(Object source, Incident incident, String eventType) {
        super(source);
        this.incident = incident;
        this.eventType = eventType;
    }
}
