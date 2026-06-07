package com.monitor.docker_monitor.service;
import com.monitor.docker_monitor.model.SystemMetrics;
import com.sun.management.OperatingSystemMXBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;

@Slf4j
@Service
public class SystemMonitoringService {
    @Value("${monitor.cpu.threshold}")
    private int cpuThreshold;

    @Value("${monitor.memory.threshold}")
    private int memoryThreshold;

    @Autowired
    private AlertService alertService;

    @Autowired
    private EmailService emailService;

    public void monitorSystem() {

        try {

            OperatingSystemMXBean osBean =
                    (OperatingSystemMXBean)
                            ManagementFactory
                                    .getOperatingSystemMXBean();

            double cpu =
                    osBean.getCpuLoad() * 100;

            double totalMemory =
                    osBean.getTotalMemorySize();

            double freeMemory =
                    osBean.getFreeMemorySize();

            double usedMemoryPercent =
                    ((totalMemory - freeMemory)
                            / totalMemory) * 100;

            log.info(
                    "SYSTEM CPU={} MEMORY={}",
                    String.format("%.2f", cpu),
                    String.format("%.2f", usedMemoryPercent)
            );

            if (cpu > cpuThreshold) {

                String key = "SYSTEM_CPU";

                if (alertService.shouldSendAlert(key)) {

                    emailService.sendAlert(
                            "System CPU Alert",
                            "CPU Usage : "
                                    + cpu + "%"
                    );
                }
            }

            if (usedMemoryPercent > memoryThreshold) {

                String key = "SYSTEM_MEMORY";

                if (alertService.shouldSendAlert(key)) {

                    emailService.sendAlert(
                            "System Memory Alert",
                            "Memory Usage : "
                                    + usedMemoryPercent + "%"
                    );
                }
            }

        } catch (Exception e) {

            log.error(
                    "System Monitoring Failed",
                    e
            );
        }
    }
    public SystemMetrics getCurrentMetrics() {

        OperatingSystemMXBean osBean =
                (OperatingSystemMXBean)
                        ManagementFactory
                                .getOperatingSystemMXBean();

        double cpu =
                osBean.getCpuLoad() * 100;

        double total =
                osBean.getTotalMemorySize();

        double free =
                osBean.getFreeMemorySize();

        double used =
                ((total - free) / total) * 100;

        SystemMetrics metrics =
                new SystemMetrics();

        metrics.setCpuUsage(cpu);
        metrics.setMemoryUsage(used);

        return metrics;
    }

}
