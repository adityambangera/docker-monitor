package com.monitor.docker_monitor.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.Container;
import com.monitor.docker_monitor.model.ContainerResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DockerMonitoringService {

    @Autowired
    private DockerClient dockerClient;

    @Autowired
    private AlertService alertService;

    @Autowired
    private EmailService emailService;

    private final DecimalFormat df =
            new DecimalFormat("#.##");

    public void monitorContainers() {

        try {

            List<Container> containers =
                    dockerClient
                            .listContainersCmd()
                            .withShowAll(true)
                            .exec();

            log.info(
                    "Discovered {} Docker Containers",
                    containers.size()
            );

            for (Container container : containers) {

                inspectContainer(container);

            }

        } catch (Exception e) {

            log.error(
                    "Docker Monitoring Failed",
                    e
            );
        }
    }

    private void inspectContainer(
            Container container
    ) {

        try {

            String containerId =
                    container.getId();

            String containerName =
                    container.getNames()[0];

            String status =
                    container.getStatus();

            InspectContainerResponse inspect =
                    dockerClient
                            .inspectContainerCmd(
                                    containerId
                            )
                            .exec();

            long memoryLimit =
                    inspect.getHostConfig()
                            .getMemory();

            log.info(
                    "Container={} Status={}",
                    containerName,
                    status
            );

            if (status != null &&
                    status.toLowerCase()
                            .contains("exited")) {

                String alertKey =
                        "CONTAINER_DOWN_"
                                + containerName;

                if (alertService
                        .shouldSendAlert(
                                alertKey
                        )) {

                    emailService.sendAlert(
                            "Docker Container Down",
                            "Container "
                                    + containerName
                                    + " is stopped."
                    );
                }
            }

        } catch (Exception e) {

            log.error(
                    "Container Inspection Failed",
                    e
            );
        }
    }
    public List<ContainerResponse>
    getContainers() {

        List<ContainerResponse> result =
                new ArrayList<>();

        List<Container> containers =
                dockerClient
                        .listContainersCmd()
                        .withShowAll(true)
                        .exec();

        for (Container container :
                containers) {

            ContainerResponse response =
                    new ContainerResponse();

            response.setId(
                    container.getId()
            );

            response.setName(
                    container.getNames()[0]
            );

            response.setStatus(
                    container.getStatus()
            );

            result.add(response);
        }

        return result;
    }
}