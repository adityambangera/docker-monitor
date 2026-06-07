package com.monitor.docker_monitor.model;
import lombok.Data;

@Data
public class ContainerMetric {

    private String containerId;

    private String containerName;

    private String status;

    private double cpuUsage;

    private double memoryUsage;

    private long memoryUsed;

    private long memoryLimit;
}
