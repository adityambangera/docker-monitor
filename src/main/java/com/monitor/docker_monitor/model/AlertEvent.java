package com.monitor.docker_monitor.model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AlertEvent {
    private String type;

    private String resource;

    private String message;

    private LocalDateTime timestamp;
}

