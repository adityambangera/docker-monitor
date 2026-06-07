package com.monitor.docker_monitor.scheduler;
import com.monitor.docker_monitor.service.DockerMonitoringService;
import com.monitor.docker_monitor.service.LinuxServiceMonitoringService;
import com.monitor.docker_monitor.service.SystemMonitoringService;
import com.monitor.docker_monitor.service.WindowsServiceMonitoringService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MonitoringScheduler {
    @Autowired
    private SystemMonitoringService
            systemMonitoringService;
    @Autowired
    private DockerMonitoringService
            dockerMonitoringService;
    @Autowired
    private LinuxServiceMonitoringService
            linuxServiceMonitoringService;

    @Autowired
    private WindowsServiceMonitoringService
            windowsServiceMonitoringService;
    @Scheduled(fixedDelayString = "${monitor.interval}")
    public void monitor() {
        log.info(
                "Monitoring Cycle Started"
        );
        String os =
                System.getProperty("os.name")
                        .toLowerCase();

        if (os.contains("win")) {

            windowsServiceMonitoringService
                    .monitorWindowsServices();

        } else {

            linuxServiceMonitoringService
                    .monitorLinuxServices();
        }
        systemMonitoringService.monitorSystem();
        dockerMonitoringService.monitorContainers();

        log.info(
                "Monitoring Cycle Completed"
        );
    }
}
