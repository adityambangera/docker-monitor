package com.monitor.docker_monitor.controller;
import com.monitor.docker_monitor.service.AlertService;
import com.monitor.docker_monitor.service.DockerMonitoringService;
import com.monitor.docker_monitor.service.SystemMonitoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MonitoringController {
    private final SystemMonitoringService
            systemMonitoringService;

    private final DockerMonitoringService
            dockerMonitoringService;

    private final AlertService
            alertService;
    @GetMapping("/health")
    public String health() {

        return "Monitoring Application Running";
    }
    @PostMapping("/monitor/run")
    public String runMonitoring() {

        systemMonitoringService.monitorSystem();

        dockerMonitoringService.monitorContainers();

        return "Monitoring Executed";
    }
    @GetMapping("/alerts")
    public Object alerts() {

        return alertService.getAlerts();
    }
    @GetMapping("/system")
    public Object system() {

        return systemMonitoringService
                .getCurrentMetrics();
    }
    @GetMapping("/containers")
    public Object containers() {

        return dockerMonitoringService
                .getContainers();
    }
    @GetMapping("/services")
    public String services() {

        return "Service Monitoring Enabled";
    }
}
