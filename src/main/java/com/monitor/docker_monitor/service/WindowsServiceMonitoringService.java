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
public class WindowsServiceMonitoringService {

    @Value("${monitor.cpu.threshold}")
    private int cpuThreshold;

    @Value("${monitor.memory.threshold}")
    private int memoryThreshold;

    @Autowired
    private EmailService emailService;

    @Autowired
    private AlertService alertService;

    public void monitorWindowsServices() {

        try {

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "PowerShell",
                            "-Command",
                            "Get-CimInstance Win32_Service | Select Name,State,ProcessId"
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

                if (line.trim().isEmpty()
                        || line.contains("Name")
                        || line.contains("---")) {
                    continue;
                }

                inspectService(line);
            }

        } catch (Exception e) {

            log.error(
                    "Windows Service Discovery Failed",
                    e
            );
        }
    }

    private void inspectService(
            String serviceLine
    ) {

        try {

            String[] parts =
                    serviceLine.trim()
                            .split("\\s+");

            if (parts.length < 3) {
                return;
            }

            ServiceMetric metric =
                    new ServiceMetric();

            metric.setServiceName(parts[0]);

            metric.setStatus(parts[1]);

            long pid = 0;

            try {
                pid = Long.parseLong(
                        parts[parts.length - 1]
                );
            } catch (Exception ignored) {
            }

            metric.setPid(pid);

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
                    "Failed Monitoring Windows Service",
                    e
            );
        }
    }

    private void populateCpuAndMemory(
            long pid,
            ServiceMetric metric
    ) {

        try {

            String command =
                    "Get-Process -Id " + pid +
                            " | Select-Object CPU,WorkingSet" +
                            " | ConvertTo-Csv -NoTypeInformation";

            ProcessBuilder pb =
                    new ProcessBuilder(
                            "powershell",
                            "-Command",
                            command
                    );

            Process process = pb.start();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    process.getInputStream()
                            )
                    );

            String line;

            int lineNo = 0;

            while ((line = reader.readLine()) != null) {

                lineNo++;

                log.debug("PS OUTPUT [{}] {}", lineNo, line);

                // Skip CSV header
                if (lineNo == 1) {
                    continue;
                }

                line = line.replace("\"", "");

                String[] values =
                        line.split(",");

                if (values.length < 2) {
                    return;
                }

                double cpu = 0.0;

                if (values[0] != null
                        && !values[0].trim().isEmpty()) {

                    cpu =
                            Double.parseDouble(
                                    values[0].trim()
                            );
                }

                double memoryMb =
                        Double.parseDouble(
                                values[1].trim()
                        ) / (1024 * 1024);

                metric.setCpuUsage(cpu);

                metric.setMemoryUsage(memoryMb);

                break;
            }

        } catch (Exception e) {

            log.error(
                    "CPU/MEM Collection Failed",
                    e
            );
        }
    }
    private void validateThresholds(
            ServiceMetric metric
    ) {

        if (!"Running".equalsIgnoreCase(
                metric.getStatus()
        )) {

            String key =
                    "WINDOWS_SERVICE_DOWN_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Windows Service Down",
                        metric.getServiceName()
                                + " status="
                                + metric.getStatus()
                );
            }
        }

        if (metric.getCpuUsage()
                > cpuThreshold) {

            String key =
                    "WINDOWS_CPU_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Windows Service CPU Alert",
                        metric.getServiceName()
                                + " CPU="
                                + metric.getCpuUsage()
                );
            }
        }

        if (metric.getMemoryUsage()
                > memoryThreshold) {

            String key =
                    "WINDOWS_MEM_"
                            + metric.getServiceName();

            if (alertService
                    .shouldSendAlert(key)) {

                emailService.sendAlert(
                        "Windows Service Memory Alert",
                        metric.getServiceName()
                                + " MEM="
                                + metric.getMemoryUsage()
                );
            }
        }
    }
}