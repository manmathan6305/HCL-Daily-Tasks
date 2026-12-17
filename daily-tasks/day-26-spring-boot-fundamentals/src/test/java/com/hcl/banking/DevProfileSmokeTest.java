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
@ActiveProfiles("dev")
class DevProfileSmokeTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BankingServiceProperties properties;

    @Test
    void devProfileLoadsDevConfigurationPropertiesAndActuatorHealth() throws Exception {
        assertThat(properties.environmentName()).isEqualTo("DEVELOPMENT");
        assertThat(properties.dailyTransferLimit()).isEqualByComparingTo(new BigDecimal("50000.00"));
        assertThat(properties.otpExpirySeconds()).isEqualTo(300);

        mockMvc.perform(get("/api/v1/system/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.environmentName").value("DEVELOPMENT"))
                .andExpect(jsonPath("$.dailyTransferLimit").value(50000.00))
                .andExpect(jsonPath("$.otpExpirySeconds").value(300));

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
