package com.hcl.banking;

import com.hcl.banking.config.BankingServiceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class ProdProfileSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BankingServiceProperties properties;

    @Test
    void prodProfileLoadsProdConfigurationPropertiesAndActuatorHealth() throws Exception {
        assertThat(properties.environmentName()).isEqualTo("PRODUCTION");
        assertThat(properties.dailyTransferLimit()).isEqualByComparingTo(new BigDecimal("500000.00"));
        assertThat(properties.otpExpirySeconds()).isEqualTo(120);

        mockMvc.perform(get("/api/v1/system/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentName").value("PRODUCTION"))
                .andExpect(jsonPath("$.dailyTransferLimit").value(500000.00))
                .andExpect(jsonPath("$.supportEmail").value("ops@hcl-banking.com"));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
