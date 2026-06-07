package com.monitor.docker_monitor.model;
import lombok.Data;

@Data
public class ContainerResponse {
    private String id;

    private String name;

    private String status;
}
