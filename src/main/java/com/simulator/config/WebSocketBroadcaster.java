package com.simulator.config;

import com.simulator.event.IncidentStateEvent;
import com.simulator.event.LogGeneratedEvent;
import com.simulator.event.MetricsGeneratedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketBroadcaster {

    private final SimpMessagingTemplate messagingTemplate;

    @EventListener
    public void handleLogGenerated(LogGeneratedEvent event) {
        log.trace("Broadcasting log entry to WS for system {}", event.getLogEntry().getSystemId());
        messagingTemplate.convertAndSend("/topic/logs", event.getLogEntry());
    }

    @EventListener
    public void handleMetricsGenerated(MetricsGeneratedEvent event) {
        log.trace("Broadcasting metrics snapshot to WS for system {}", event.getMetricsSnapshot().getSystemId());
        messagingTemplate.convertAndSend("/topic/metrics", event.getMetricsSnapshot());
    }

    @EventListener
    public void handleIncidentStateChanged(IncidentStateEvent event) {
        log.info("Broadcasting incident alert [Type: {}] to WS", event.getEventType());
        messagingTemplate.convertAndSend("/topic/incidents", event);
    }
}
