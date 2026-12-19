package com.hcl.rest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccountModulePart2Test {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void accountsSupportXmlNegotiationAndPartialPatch() throws Exception {
        mockMvc.perform(get("/api/v1/accounts/ACC10001")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/AccountResponse/accountNumber").string("ACC10001"))
                .andExpect(xpath("/AccountResponse/branchCode").string("BR001"));

        mockMvc.perform(patch("/api/v1/accounts/ACC10001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                { "branchCode": "BR002" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.branchCode").value("BR002"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value(125000.00));
    }

    @Test
    void nestedAccountTransactionsAndCustomerAccountsWork() throws Exception {
        mockMvc.perform(get("/api/v1/customers/CUST001/accounts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/v1/accounts/ACC10001/transactions")
                        .accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));

        mockMvc.perform(post("/api/v1/accounts/ACC10001/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "txnType": "DEBIT",
                                  "channel": "UPI",
                                  "amount": 5000.00,
                                  "description": "Utility bill payment"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/accounts/ACC10001/transactions/TXN5003")))
                .andExpect(jsonPath("$.balanceAfter").value(120000.00));

        mockMvc.perform(post("/api/v1/accounts/ACC10001/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "txnType": "DEBIT",
                                  "channel": "NEFT",
                                  "amount": 999999.00,
                                  "description": "Overdraft attempt"
                                }
                                """))
                .andExpect(status().isConflict());
    }
}
