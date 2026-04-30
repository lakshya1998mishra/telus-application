package com.telus.project.DTO;

public record HealthMetadataDTO(
        String applicationName,
        String timestamp,
        String buildVersion,
        String configValue
) {}
