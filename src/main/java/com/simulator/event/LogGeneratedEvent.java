package com.simulator.event;

import com.simulator.model.LogEntry;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class LogGeneratedEvent extends ApplicationEvent {
    private final LogEntry logEntry;

    public LogGeneratedEvent(Object source, LogEntry logEntry) {
        super(source);
        this.logEntry = logEntry;
    }
}
