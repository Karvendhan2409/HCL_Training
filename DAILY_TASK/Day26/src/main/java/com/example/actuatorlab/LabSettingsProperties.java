package com.example.actuatorlab;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Externalized application settings bound from {@code app.lab.*}.
 */
@Validated
@ConfigurationProperties(prefix = "app.lab")
public class LabSettingsProperties {
    @NotBlank
    private String environmentName;

    @Min(1)
    @Max(10)
    private int maxRetries;

    @NotBlank
    private String bannerMessage;

    public String getEnvironmentName() {
        return environmentName;
    }

    public void setEnvironmentName(String environmentName) {
        this.environmentName = environmentName;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public String getBannerMessage() {
        return bannerMessage;
    }

    public void setBannerMessage(String bannerMessage) {
        this.bannerMessage = bannerMessage;
    }
}
