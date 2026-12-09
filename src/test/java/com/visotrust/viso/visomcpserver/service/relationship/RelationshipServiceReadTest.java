/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.relationship;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.visotrust.viso.visomcpserver.config.ApiClientConfig;
import com.visotrust.viso.visomcpserver.model.nthparty.NthParty;
import com.visotrust.viso.visomcpserver.model.relationship.Relationship;
import com.visotrust.viso.visomcpserver.model.relationship.RiskAcceptanceStatus;
import com.visotrust.viso.visomcpserver.service.ApiService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.execution.DefaultToolCallResultConverter;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class RelationshipServiceReadTest {

    private static final String BASE_URL = "https://api.example.test";

    private MockRestServiceServer server;
    private RelationshipService service;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new ApiClientConfig().restTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        service = new RelationshipService(new ApiService(restTemplate, BASE_URL, "api-token"));
    }

    @AfterEach
    void verifyServer() {
        server.verify();
    }

    @Test
    void readsWhoAcceptedTheRiskAndWhen() {
        respondTo(
                "/api/v1/relationships/7",
                """
                {
                  "id": 7,
                  "name": "Acme",
                  "riskAcceptanceStatus": "RISK_ACCEPTED",
                  "riskAcceptedBy": {
                    "firstName": "Ada",
                    "lastName": "Lovelace",
                    "email": "ada@example.test",
                    "businessUnit": "Security"
                  },
                  "riskAcceptedDate": "2026-03-04T15:30:00Z"
                }
                """);

        Relationship relationship = service.getRelationshipById(7L);

        assertThat(relationship.riskAcceptanceStatus())
                .isEqualTo(RiskAcceptanceStatus.RISK_ACCEPTED);
        assertThat(relationship.riskAcceptedBy().email()).isEqualTo("ada@example.test");
        assertThat(relationship.riskAcceptedBy().businessUnit()).isEqualTo("Security");
        assertThat(relationship.riskAcceptedDate().toInstant())
                .isEqualTo(Instant.parse("2026-03-04T15:30:00Z"));
    }

    @Test
    void listsRelationshipsWithEveryFieldTheApiReturns() {
        respondTo(
                "/api/v1/relationships",
                """
                [
                  {
                    "id": 7,
                    "name": "Acme",
                    "externalId": "ACME-01",
                    "assessmentLead": {"email": "lead@example.test"},
                    "dimensionCoverage": {"covered": 3}
                  }
                ]
                """);

        String toolResult =
                new DefaultToolCallResultConverter()
                        .convert(service.getAllRelationships(), List.class);

        assertThat(toolResult)
                .contains("\"externalId\":\"ACME-01\"")
                .contains("\"assessmentLead\":{\"email\":\"lead@example.test\"}")
                .contains("\"dimensionCoverage\":{\"covered\":3}");
    }

    @Test
    void getsTheRelationshipsNthPartiesInTheOrderReturned() {
        respondTo(
                "/api/v1/relationships/7/nth-parties",
                """
                [
                  {"orgId": 21, "name": "Amazon Web Services", "homepage": "https://aws.amazon.com"},
                  {"orgId": 34, "name": "Schellman", "homepage": null}
                ]
                """);

        List<NthParty> nthParties = service.getRelationshipNthParties(7L);

        assertThat(nthParties)
                .containsExactly(
                        new NthParty(21L, "Amazon Web Services", "https://aws.amazon.com"),
                        new NthParty(34L, "Schellman", null));
    }

    private void respondTo(String path, String json) {
        server.expect(requestTo(BASE_URL + path))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
    }
}
