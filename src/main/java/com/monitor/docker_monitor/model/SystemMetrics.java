package com.monitor.docker_monitor.model;
import lombok.Data;

@Data
public class SystemMetrics {
    private double cpuUsage;

    private double memoryUsage;
}
