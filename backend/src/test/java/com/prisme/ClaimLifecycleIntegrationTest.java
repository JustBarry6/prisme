package com.prisme;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.prisme.assistant.application.ClaimAnalyzer;
import com.prisme.support.PostgresTestContainer;
import com.prisme.support.TestUsers;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * End-to-end test of the backend: HTTP API, security, all modules, events and the real PostgreSQL schema.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresTestContainer.class)
class ClaimLifecycleIntegrationTest {

    private static final Duration EVENT_TIMEOUT = Duration.ofSeconds(10);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    /** The language model is not called in this test. */
    @MockitoBean
    private ClaimAnalyzer claimAnalyzer;

    private final TestUsers customer = TestUsers.customer();
    private final TestUsers handler = TestUsers.handler();

    @Test
    void claimGoesThroughTheWholeWorkflow() throws Exception {
        String claimId = submitClaim("2500.00");

        mvc.perform(get("/api/v1/claims/{id}/workflow", claimId).with(handler.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.availableTransitions").value(hasItem("IN_REVIEW")));

        transition(claimId, handler, "{\"targetStatus\":\"IN_REVIEW\"}").andExpect(status().isOk());
        transition(claimId, handler, "{\"targetStatus\":\"ASSESSMENT\"}").andExpect(status().isOk());
        transition(claimId, handler, "{\"targetStatus\":\"APPROVED\",\"approvedAmount\":2000.00}")
                .andExpect(status().isOk());
        transition(claimId, handler, "{\"targetStatus\":\"PAID\",\"comment\":\"Transfer ref 4711\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"))
                .andExpect(jsonPath("$.approvedAmount.amount").value(2000.00))
                .andExpect(jsonPath("$.history.length()").value(5));

        // The claim list and the reporting read model are updated asynchronously from events
        await().atMost(EVENT_TIMEOUT)
                .untilAsserted(() -> mvc.perform(
                                get("/api/v1/claims").param("status", "PAID").with(handler.token()))
                        .andExpect(jsonPath("$.content[*].id").value(hasItem(claimId))));
        await().atMost(EVENT_TIMEOUT)
                .untilAsserted(() -> assertThat(jdbc.queryForObject(
                                "SELECT closed_at IS NOT NULL FROM reporting.claim_report_entry WHERE claim_id = ?::uuid",
                                Boolean.class,
                                claimId))
                        .isTrue());
    }

    @Test
    void approvalAboveTheThresholdNeedsASeniorHandler() throws Exception {
        String claimId = submitClaim("50000.00");
        transition(claimId, handler, "{\"targetStatus\":\"IN_REVIEW\"}").andExpect(status().isOk());
        transition(claimId, handler, "{\"targetStatus\":\"ASSESSMENT\"}").andExpect(status().isOk());

        transition(claimId, handler, "{\"targetStatus\":\"APPROVED\",\"approvedAmount\":45000}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("SENIOR_APPROVAL_REQUIRED"));

        transition(claimId, TestUsers.seniorHandler(), "{\"targetStatus\":\"APPROVED\",\"approvedAmount\":45000}")
                .andExpect(status().isOk());
    }

    @Test
    void rejectionWithoutReasonIsRefused() throws Exception {
        String claimId = submitClaim("800");
        transition(claimId, handler, "{\"targetStatus\":\"IN_REVIEW\"}").andExpect(status().isOk());

        transition(claimId, handler, "{\"targetStatus\":\"REJECTED\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("REJECTION_REASON_REQUIRED"));
    }

    @Test
    void customersOnlySeeTheirOwnClaims() throws Exception {
        String claimId = submitClaim("300");

        mvc.perform(get("/api/v1/claims/{id}", claimId).with(customer.token())).andExpect(status().isOk());
        mvc.perform(get("/api/v1/claims/{id}", claimId)
                        .with(TestUsers.customer().token()))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/claims").with(customer.token())).andExpect(status().isForbidden());
        transition(claimId, customer, "{\"targetStatus\":\"IN_REVIEW\"}").andExpect(status().isForbidden());
    }

    @Test
    void invalidSubmissionsAreRejectedWithFieldErrors() throws Exception {
        mvc.perform(post("/api/v1/claims")
                        .with(customer.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"policyNumber\":\"invalid\",\"claimedAmount\":-5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.policyNumber").exists())
                .andExpect(jsonPath("$.errors.claimedAmount").exists())
                .andExpect(jsonPath("$.errors.type").exists());
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mvc.perform(get("/api/v1/claims")).andExpect(status().isUnauthorized());
    }

    @Test
    void theAuditHistoryCannotBeModified() throws Exception {
        String claimId = submitClaim("100");

        assertThatThrownBy(() -> jdbc.update(
                        "UPDATE workflow.status_transition SET actor_name = 'someone else' WHERE claim_id = ?::uuid",
                        claimId))
                .hasMessageContaining("append-only");
    }

    private String submitClaim(String amount) throws Exception {
        String body = """
                {
                  "policyNumber": "POL-12345678",
                  "type": "WATER_DAMAGE",
                  "incidentDate": "%s",
                  "location": {"street": "Example Street 1", "postalCode": "10115", "city": "Berlin", "country": "DE"},
                  "description": "A pipe burst in the kitchen and flooded the floor.",
                  "claimedAmount": %s
                }
                """.formatted(LocalDate.now().minusDays(3), amount);
        String response = mvc.perform(post("/api/v1/claims")
                        .with(customer.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.claimNumber").value(matchesPattern("CLM-\\d{4}-\\d{6}")))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.id");
    }

    private ResultActions transition(String claimId, TestUsers user, String body) throws Exception {
        return mvc.perform(post("/api/v1/claims/{id}/transitions", claimId)
                .with(user.token())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
