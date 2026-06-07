package com.monitor.docker_monitor.service;
import com.monitor.docker_monitor.model.AlertEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
@Service
public class AlertService {
    private final Map<String, LocalDateTime>
            alertCache =
            new ConcurrentHashMap<>();
    private final List<AlertEvent> alerts =
            new CopyOnWriteArrayList<>();

    private static final int
            ALERT_INTERVAL_MINUTES = 30;

    public boolean shouldSendAlert(
            String alertKey
    ) {

        LocalDateTime now =
                LocalDateTime.now();

        LocalDateTime lastAlert =
                alertCache.get(alertKey);

        if (lastAlert == null) {

            log.warn(
                    "New Alert Triggered {}",
                    alertKey
            );

            alertCache.put(
                    alertKey,
                    now
            );

            return true;
        }
        log.info(
                "Alert Suppressed For {}",
                alertKey
        );

        return false;
    }
    public void addAlert(
            String type,
            String resource,
            String message
    ) {

        AlertEvent alert =
                new AlertEvent();

        alert.setType(type);
        alert.setResource(resource);
        alert.setMessage(message);
        alert.setTimestamp(
                LocalDateTime.now()
        );

        alerts.add(alert);
    }
    public List<AlertEvent> getAlerts() {

        return alerts;
    }
}


