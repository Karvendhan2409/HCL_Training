package com.example.actuatorlab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(LabSettingsProperties.class)
public class ActuatorProfileLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(ActuatorProfileLabApplication.class, args);
    }
}
