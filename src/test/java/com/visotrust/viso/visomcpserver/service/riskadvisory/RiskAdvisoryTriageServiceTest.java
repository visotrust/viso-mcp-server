/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.visotrust.viso.visomcpserver.config.ApiClientConfig;
import com.visotrust.viso.visomcpserver.model.riskadvisory.AdvisoryStatus;
import com.visotrust.viso.visomcpserver.model.riskadvisory.AdvisoryTriage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.TriagedRiskAdvisory;
import com.visotrust.viso.visomcpserver.model.riskadvisory.TriagedRiskAdvisoryPage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponse;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponseDetail;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponsePage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponseStatus;
import com.visotrust.viso.visomcpserver.service.ApiService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

/** The tools for an organization's triage of risk advisories and its vendors' responses. */
class RiskAdvisoryTriageServiceTest {

    private static final String BASE_URL = "https://api.example.test";
    private static final String CALLER_JWT = "caller-jwt";
    private static final UUID ID = UUID.fromString("3f2b8c1e-0000-4000-8000-000000000003");
    private static final String TRIAGED_JSON =
            """
            {"advisory": {"id": "%s", "vendorOrgId": 42, "vendorOrgName": "Acme", "type": "SECURITY",
                          "title": "Breach at Acme", "publishedDate": "2026-12-01", "material": true},
             "status": "REQUESTING_VENDOR_RESPONSES", "statusAutomatic": false,
             "assignee": {"id": 7, "firstName": "Ada", "lastName": "Lovelace", "email": "ada@example.com"},
             "vendorResponses": {"asked": 3, "reached": 2, "responded": 1, "overdue": true,
                                 "targetFixDatePassed": false}}
            """
                    .formatted(ID);
    private static final String TRIAGE_JSON =
            """
            {"riskAdvisoryId": "%s", "status": "RESOLVED", "statusAutomatic": false,
             "subscribers": [{"id": 8, "email": "grace@example.com"}]}
            """
                    .formatted(ID);
    private static final String VENDOR_JSON =
            """
            {"relationshipId": 11, "vendorName": "Acme", "tier": "Critical",
             "contact": {"firstName": "Bea", "email": "bea@acme.example"},
             "status": "AFFECTED_REMEDIATING", "withdrawn": false, "dueDate": "2026-12-20",
             "overdue": false, "sentDate": "2026-12-10T09:00:00Z",
             "answer": {"targetFixDate": "2027-01-15", "responseText": "<p>Patching.</p>",
                        "signerName": "Bea Baz", "signerTitle": "CISO",
                        "submittedDate": "2026-12-12T10:00:00Z"},
             "versionCount": 2}
            """;

    private MockRestServiceServer server;
    private RiskAdvisoryTriageService service;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new ApiClientConfig().restTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        service = new RiskAdvisoryTriageService(new ApiService(restTemplate, BASE_URL, null));
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken("caller", CALLER_JWT, List.of()));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listsAPageWithTheClientsTriageOfEachAdvisory() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/triage?page=0&size=100"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + CALLER_JWT))
                .andRespond(
                        withSuccess("[" + TRIAGED_JSON + "]", MediaType.APPLICATION_JSON)
                                .header("X-Total-Count", "1"));

        TriagedRiskAdvisoryPage page = service.getTriagedRiskAdvisories(null, null, null);

        assertThat(page.totalCount()).isEqualTo(1);
        assertThat(page.hasMore()).isFalse();
        TriagedRiskAdvisory advisory = page.advisories().getFirst();
        assertThat(advisory.advisory().title()).isEqualTo("Breach at Acme");
        assertThat(advisory.status()).isEqualTo(AdvisoryStatus.REQUESTING_VENDOR_RESPONSES);
        assertThat(advisory.assignee().email()).isEqualTo("ada@example.com");
        assertThat(advisory.vendorResponses())
                .isEqualTo(new TriagedRiskAdvisory.VendorResponseCounts(3, 2, 1, true, false));
        server.verify();
    }

    /** Each status is sent once. */
    @Test
    void filtersByStatus_andSaysWhenMorePagesFollow() {
        server.expect(
                        requestTo(
                                BASE_URL
                                        + "/api/v1/risk-advisories/triage?status=NEEDS_EVALUATION&status=NOT_RELEVANT&page=1&size=500"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("[" + TRIAGED_JSON + "]", MediaType.APPLICATION_JSON)
                                .header("X-Total-Count", "1200"));
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/triage?page=0&size=100"))
                .andRespond(
                        withSuccess("[]", MediaType.APPLICATION_JSON).header("X-Total-Count", "0"));

        TriagedRiskAdvisoryPage page =
                service.getTriagedRiskAdvisories(
                        Arrays.asList(
                                AdvisoryStatus.NEEDS_EVALUATION,
                                null,
                                AdvisoryStatus.NOT_RELEVANT,
                                AdvisoryStatus.NEEDS_EVALUATION),
                        1,
                        10_000);

        assertThat(page.size()).isEqualTo(500);
        assertThat(page.hasMore()).isTrue();
        assertThat(service.getTriagedRiskAdvisories(List.of(), null, null).advisories()).isEmpty();
        server.verify();
    }

    @Test
    void getsOneAdvisorysTriage() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID + "/triage"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(TRIAGE_JSON, MediaType.APPLICATION_JSON));

        AdvisoryTriage triage = service.getRiskAdvisoryTriage(ID);

        assertThat(triage.status()).isEqualTo(AdvisoryStatus.RESOLVED);
        assertThat(triage.assignee()).isNull();
        assertThat(triage.subscribers()).extracting("email").containsExactly("grace@example.com");
        server.verify();
    }

    @Test
    void setsTheStatus_andReturnsTheTriageAsItStandsAfterwards() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID + "/triage/status"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", "Bearer " + CALLER_JWT))
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andRespond(withSuccess(TRIAGE_JSON, MediaType.APPLICATION_JSON));

        assertThat(service.setRiskAdvisoryStatus(ID, AdvisoryStatus.RESOLVED).status())
                .isEqualTo(AdvisoryStatus.RESOLVED);
        server.verify();
    }

    /** The model learns why: the API's reason reaches it in the error. */
    @Test
    void aRefusedChangeSaysWhy() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID + "/triage/status"))
                .andRespond(
                        withStatus(HttpStatus.BAD_REQUEST)
                                .contentType(MediaType.APPLICATION_JSON)
                                .body(
                                        "{\"detail\": \"No vendors were asked about this advisory, so it reopens to Needs evaluation.\"}"));

        assertThatThrownBy(
                        () ->
                                service.setRiskAdvisoryStatus(
                                        ID, AdvisoryStatus.REQUESTING_VENDOR_RESPONSES))
                .isInstanceOf(HttpClientErrorException.BadRequest.class)
                .hasMessageContaining("so it reopens to Needs evaluation");
        server.verify();
    }

    @Test
    void listsAPageOfTheVendorsAsked() {
        server.expect(
                        requestTo(
                                BASE_URL
                                        + "/api/v1/risk-advisories/"
                                        + ID
                                        + "/vendor-responses?page=0&size=2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess(
                                        "[" + VENDOR_JSON + "," + VENDOR_JSON + "]",
                                        MediaType.APPLICATION_JSON)
                                .header("X-Total-Count", "5"));

        VendorResponsePage page = service.getRiskAdvisoryVendorResponses(ID, null, 2);

        assertThat(page.hasMore()).isTrue();
        VendorResponse vendor = page.vendors().getFirst();
        assertThat(vendor.relationshipId()).isEqualTo(11L);
        assertThat(vendor.status()).isEqualTo(VendorResponseStatus.AFFECTED_REMEDIATING);
        assertThat(vendor.contact().email()).isEqualTo("bea@acme.example");
        assertThat(vendor.answer().targetFixDate()).isEqualTo(LocalDate.of(2027, 1, 15));
        assertThat(vendor.viewedDate()).isNull();
        server.verify();
    }

    @Test
    void getsOneVendorsResponseWithItsVersionsAndEvidence() {
        server.expect(
                        requestTo(
                                BASE_URL
                                        + "/api/v1/risk-advisories/"
                                        + ID
                                        + "/vendor-responses/11"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess(
                                """
                                {"response": %s,
                                 "versions": [
                                   {"version": 1, "status": "STILL_INVESTIGATING", "submittedDate": "2026-12-11T10:00:00Z"},
                                   {"version": 2, "status": "SOME_NEW_STATUS", "submittedDate": "2026-12-12T10:00:00Z"}],
                                 "evidence": [{"artifactId": 900, "fileName": "patch-plan.pdf", "version": 2}]}
                                """
                                        .formatted(VENDOR_JSON),
                                MediaType.APPLICATION_JSON));

        VendorResponseDetail detail = service.getRiskAdvisoryVendorResponse(ID, 11L);

        assertThat(detail.response().vendorName()).isEqualTo("Acme");
        // A status this server doesn't know yet reads as null rather than failing the response.
        assertThat(detail.versions())
                .extracting(VendorResponseDetail.Version::status)
                .containsExactly(VendorResponseStatus.STILL_INVESTIGATING, null);
        assertThat(detail.evidence())
                .containsExactly(new VendorResponseDetail.Evidence(900L, "patch-plan.pdf", 2));
        server.verify();
    }
}
