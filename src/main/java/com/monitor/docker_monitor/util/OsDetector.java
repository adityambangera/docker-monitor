package com.monitor.docker_monitor.util;

public class OsDetector {
    private OsDetector() {
    }

    public static boolean isWindows() {

        return System.getProperty(
                        "os.name"
                ).toLowerCase()
                .contains("win");
    }

    public static boolean isLinux() {

        return System.getProperty(
                        "os.name"
                ).toLowerCase()
                .contains("linux");
    }
}
