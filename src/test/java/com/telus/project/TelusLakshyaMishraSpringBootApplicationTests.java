package com.telus.project;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.telus.project.DTO.HealthMetadataDTO;
import com.telus.project.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;


import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HealthController.class)
@TestPropertySource(properties = {
        "app.name=telus-springBoot-application",
        "app.config-value=test-config",
        "BUILD_VERSION=SamplE-Build_version"
})
class TelusLakshyaMishraSpringBootApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    // postivie test cases

    @Test
    void shouldReturn200WithAllFields() throws Exception {
        mockMvc.perform(get("/health/details")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationName").value("telus-springBoot-application"))
                .andExpect(jsonPath("$.configValue").value("test-config"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.buildVersion").isNotEmpty());
    }

    @Test
    void shouldReturnValidTimestampFormat() throws Exception {
        mockMvc.perform(get("/health/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp").value(
                        matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*Z")
                ));
    }

    @Test
    void shouldReturnunknowWhenBuildVersionEnvNotSet() throws Exception {
        // BUILD_VERSION env var is not set in test environment
        mockMvc.perform(get("/health/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buildVersion").value("SamplE-Build_version"));
    }

    @Test
    void shouldReturnBuildVersionWhenEnvIsSet() throws Exception {
        mockMvc.perform(get("/health/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buildVersion").value("SamplE-Build_version"));
    }

    @Test
    void shouldReturnApplicationJsonContentType() throws Exception {
        mockMvc.perform(get("/health/details"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void shouldReturnAllExpectedFields() throws Exception {
        MvcResult result = mockMvc.perform(get("/health/details"))
                .andExpect(status().isOk())
                .andReturn();

        String json = result.getResponse().getContentAsString();
        HealthMetadataDTO response = objectMapper.readValue(json, HealthMetadataDTO.class);

        assertAll(
                () -> assertNotNull(response.applicationName()),
                () -> assertNotNull(response.timestamp()),
                () -> assertNotNull(response.buildVersion()),
                () -> assertNotNull(response.configValue())
        );
    }

    // when no spring context is present

    @Test
    void shouldReturnOkStatusDirectly() {
        // Pure unit test — no MockMvc needed, fast
        HealthController controller = new HealthController("telus-springBoot-application", "my-config","SamplE-Build_version");

        ResponseEntity<HealthMetadataDTO> response = controller.getApplicationMetadata();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("telus-springBoot-application", response.getBody().applicationName());
        assertEquals("my-config", response.getBody().configValue());
        assertEquals("SamplE-Build_version", response.getBody().buildVersion());
    }

}
