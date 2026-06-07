package com.monitor.docker_monitor.model;
import lombok.Data;

@Data
public class ServiceMetric {

    private String serviceName;

    private long pid;

    private String status;

    private double cpuUsage;

    private double memoryUsage;
}
