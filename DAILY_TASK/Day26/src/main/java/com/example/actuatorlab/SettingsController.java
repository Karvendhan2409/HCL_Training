package com.example.actuatorlab;

import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {
    private final LabSettingsProperties settings;
    private final Environment environment;

    public SettingsController(LabSettingsProperties settings, Environment environment) {
        this.settings = settings;
        this.environment = environment;
    }

    @GetMapping
    public SettingsResponse currentSettings() {
        return new SettingsResponse(
                List.of(environment.getActiveProfiles()),
                settings.getEnvironmentName(),
                settings.getMaxRetries(),
                settings.getBannerMessage());
    }

    public record SettingsResponse(
            List<String> activeProfiles,
            String environmentName,
            int maxRetries,
            String bannerMessage) {
    }
}
