package com.telus.project.controller;

import com.telus.project.DTO.HealthMetadataDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final String appName;
    private final String configValue;
    private final String buildVersion;

    public HealthController(
            @Value("${spring.application.name}") String appName,
            @Value("${app.config-value}") String configValue,
            @Value("${BUILD_VERSION:SamplE-Build_version}") String buildVersion
    ) {
        this.appName = appName;
        this.configValue = configValue;
        this.buildVersion=buildVersion;
    }


    @GetMapping("/details")
    public ResponseEntity<HealthMetadataDTO> getApplicationMetadata(){
        return ResponseEntity.ok(new HealthMetadataDTO(appName,
                Instant.now().toString(),
                buildVersion,
                configValue));

    }
}
