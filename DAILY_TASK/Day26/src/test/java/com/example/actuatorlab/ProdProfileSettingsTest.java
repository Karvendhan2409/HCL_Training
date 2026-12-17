package com.example.actuatorlab;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class ProdProfileSettingsTest {

    @Autowired
    private LabSettingsProperties properties;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void bindsProdConfigurationProperties() {
        assertEquals("production", properties.getEnvironmentName());
        assertEquals(5, properties.getMaxRetries());
        assertEquals("Production profile active", properties.getBannerMessage());
    }

    @Test
    void exposesProdSettingsEndpoint() throws Exception {
        mockMvc.perform(get("/api/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeProfiles[0]").value("prod"))
                .andExpect(jsonPath("$.environmentName").value("production"))
                .andExpect(jsonPath("$.maxRetries").value(5))
                .andExpect(jsonPath("$.bannerMessage").value("Production profile active"));
    }
}
