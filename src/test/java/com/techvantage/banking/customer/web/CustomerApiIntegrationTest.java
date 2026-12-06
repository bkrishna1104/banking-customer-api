package com.techvantage.banking.customer.web;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/** Boots the full application with a 50-customer dataset and exercises the HTTP contract. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void seededCustomerCanBeRetrieved() throws Exception {
        mvc.perform(get("/api/v1/customers/CUST000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST000001"))
                .andExpect(jsonPath("$.email").isNotEmpty());
    }

    @Test
    void unknownCustomerReturnsProblemDetail404() throws Exception {
        mvc.perform(get("/api/v1/customers/CUST999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource not found"));
    }

    @Test
    void searchReturnsPagedResults() throws Exception {
        mvc.perform(get("/api/v1/customers").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                // >= because registerAndUpdateCustomer may run first and add one record
                .andExpect(jsonPath("$.totalElements").value(greaterThanOrEqualTo(50)));
    }

    @Test
    void kycStatusIsAvailableForEverySeededCustomer() throws Exception {
        mvc.perform(get("/api/v1/customers/CUST000050/kyc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value("CUST000050"))
                .andExpect(jsonPath("$.status").isNotEmpty());
    }

    @Test
    void registerValidatesInput() throws Exception {
        mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void registerAndUpdateCustomer() throws Exception {
        String body = """
                {"firstName":"Training","lastName":"Learner","email":"learner@example.com",
                 "phone":"+00 00000 11111","dateOfBirth":"1995-03-10","city":"Pune","country":"India",
                 "segment":"RETAIL"}
                """;
        MvcResult created = mvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.customerId").value(matchesPattern("CUST\\d{6}")))
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.customerId");

        mvc.perform(get("/api/v1/customers/" + id + "/kyc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        mvc.perform(put("/api/v1/customers/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"city\":\"Kochi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Kochi"));
    }

    @Test
    void infoEndpointReportsEnvironmentAndDataset() throws Exception {
        mvc.perform(get("/api/v1/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("customer-api"))
                .andExpect(jsonPath("$.environment").value("DEV"));
    }

    @Test
    void kubernetesProbesAreExposed() throws Exception {
        mvc.perform(get("/actuator/health/liveness")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/health/readiness")).andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void openApiDocumentIsPublished() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("TechVantageSolutions Banking - Customer API"));
    }
}
