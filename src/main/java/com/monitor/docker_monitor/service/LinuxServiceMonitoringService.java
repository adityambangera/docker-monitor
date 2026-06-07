package com.monitor.docker_monitor.service;

import com.monitor.docker_monitor.model.ServiceMetric;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Slf4j
@Service
public class LinuxServiceMonitoringService {

    @Value("${monitor.cpu.threshold}")
    private int cpuThreshold;

    @Value("${monitor.memory.threshold}")
    private int memoryThreshold;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AlertService alertService;

    public void monitorLinuxServices() {

        try {

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "systemctl",
                            "list-units",
                            "--type=service",
                            "--all",
                            "--no-pager",
                            "--no-legend"
                    );

            Process process = pb.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String line;

            while ((line = reader.readLine()) != null) {

                if (!line.contains(".service")) {
                    continue;
                }

                String serviceName =
                        line.split("\\s+")[0];

                inspectService(serviceName);
            }

        } catch (Exception e) {

            log.error(
                    "Linux Service Discovery Failed",
                    e
            );
        }
    }

    private void inspectService(
            String serviceName
    ) {

        try {

            long pid =
                    getMainPid(serviceName);

            String status =
                    getServiceStatus(serviceName);

            ServiceMetric metric =
                    new ServiceMetric();

            metric.setServiceName(serviceName);
            metric.setPid(pid);
            metric.setStatus(status);

            if (pid > 0) {

                populateCpuAndMemory(
                        pid,
                        metric
                );
            }

            log.info(
                    "SERVICE={} PID={} STATUS={} CPU={} MEM={}",
                    metric.getServiceName(),
                    metric.getPid(),
                    metric.getStatus(),
                    metric.getCpuUsage(),
                    metric.getMemoryUsage()
            );

            validateThresholds(metric);

        } catch (Exception e) {

            log.error(
                    "Failed Monitoring Service {}",
                    serviceName,
                    e
            );
        }
    }

    private long getMainPid(
            String serviceName
    ) {

        try {

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "systemctl",
                            "show",
                            serviceName,
                            "-p",
                            "MainPID"
                    );

            Process process =
                    pb.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String output =
                    reader.readLine();

            if (output == null) {
                return 0;
            }

            return Long.parseLong(
                    output.replace(
                            "MainPID=",
                            ""
                    )
            );

        } catch (Exception e) {

            return 0;
        }
    }

    private String getServiceStatus(
            String serviceName
    ) {

        try {

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "systemctl",
                            "is-active",
                            serviceName
                    );

            Process process =
                    pb.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            return reader.readLine();

        } catch (Exception e) {

            return "unknown";
        }
    }

    private void populateCpuAndMemory(
            long pid,
            ServiceMetric metric
    ) {

        try {

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "ps",
                            "-p",
                            String.valueOf(pid),
                            "-o",
                            "%cpu,%mem",
                            "--no-headers"
                    );

            Process process =
                    pb.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String output =
                    reader.readLine();

            if (output == null) {
                return;
            }

            String[] parts =
                    output.trim()
                            .split("\\s+");

            metric.setCpuUsage(
                    Double.parseDouble(parts[0])
            );

            metric.setMemoryUsage(
                    Double.parseDouble(parts[1])
            );

        } catch (Exception e) {

            log.error(
                    "Failed CPU/MEM Calculation",
                    e
            );
        }
    }

    private void validateThresholds(
            ServiceMetric metric
    ) {

        if (!"active".equalsIgnoreCase(
                metric.getStatus()
        )) {

            String key =
                    "SERVICE_DOWN_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Linux Service Down",
                        "Service "
                                + metric.getServiceName()
                                + " is "
                                + metric.getStatus()
                );
            }
        }

        if (metric.getCpuUsage()
                > cpuThreshold) {

            String key =
                    "CPU_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Linux Service CPU Alert",
                        metric.getServiceName()
                                + " CPU="
                                + metric.getCpuUsage()
                                + "%"
                );
            }
        }

        if (metric.getMemoryUsage()
                > memoryThreshold) {

            String key =
                    "MEM_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Linux Service Memory Alert",
                        metric.getServiceName()
                                + " Memory="
                                + metric.getMemoryUsage()
                                + "%"
                );
            }
        }
    }
}