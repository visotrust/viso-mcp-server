/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.visotrust.viso.visomcpserver.config.ApiClientConfig;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryChanges;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryPage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryRequest;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryType;
import com.visotrust.viso.visomcpserver.model.riskadvisory.RiskAdvisory;
import com.visotrust.viso.visomcpserver.service.ApiService;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

/** The tools for the risk advisories an organization creates for itself, which only it can see. */
class RiskAdvisoryServiceOwnTest {

    private static final String BASE_URL = "https://api.example.test";
    private static final String CALLER_JWT = "caller-jwt";
    private static final UUID ID = UUID.fromString("3f2b8c1e-0000-4000-8000-000000000003");
    private static final String ADVISORY_JSON =
            "{\"id\": \"" + ID + "\", \"title\": \"Breach at Acme\", \"type\": \"SECURITY\"}";
    private static final String CURRENT_ADVISORY_JSON =
            """
            {"id": "%s", "vendorOrgId": 42, "vendorOrgName": "Acme", "type": "SECURITY",
             "title": "Breach at Acme", "description": "<p>Customer data was exposed.</p>",
             "url": "https://intel.example.com/acme", "publishedDate": "2026-11-30", "material": true,
             "remediation": "<p>Rotate keys.</p>"}
            """
                    .formatted(ID);

    private MockRestServiceServer server;
    private RiskAdvisoryService service;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new ApiClientConfig().restTemplate();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        service = new RiskAdvisoryService(new ApiService(restTemplate, BASE_URL, null));
        SecurityContextHolder.getContext()
                .setAuthentication(
                        new UsernamePasswordAuthenticationToken("caller", CALLER_JWT, List.of()));
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listsAPageWithOnlyTheFiltersGiven() {
        server.expect(
                        requestTo(
                                BASE_URL
                                        + "/api/v1/risk-advisories?search=data%20breach&orgId=42&page=0&size=100"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + CALLER_JWT))
                .andRespond(
                        withSuccess("[" + ADVISORY_JSON + "]", MediaType.APPLICATION_JSON)
                                .header("X-Total-Count", "1"));
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories?page=0&size=100"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("[]", MediaType.APPLICATION_JSON).header("X-Total-Count", "0"));

        OwnRiskAdvisoryPage filtered = service.getOwnRiskAdvisories("data breach", 42L, null, null);
        assertThat(filtered.totalCount()).isEqualTo(1);
        assertThat(filtered.hasMore()).isFalse();
        assertThat(filtered.advisories())
                .extracting(RiskAdvisory::title)
                .containsExactly("Breach at Acme");
        assertThat(service.getOwnRiskAdvisories(" ", null, null, null).advisories()).isEmpty();
        server.verify();
    }

    /**
     * Free text reaches the API as typed: no character in it can add, cut off or break a parameter.
     */
    @Test
    void sendsTheSearchExactlyAsTyped() {
        server.expect(
                        requestTo(
                                BASE_URL
                                        + "/api/v1/risk-advisories?search=AT%26T%20%2B%20%231%20%7Bx%7D%20100%25&orgId=42&page=2&size=10"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("[]", MediaType.APPLICATION_JSON).header("X-Total-Count", "0"));

        OwnRiskAdvisoryPage page = service.getOwnRiskAdvisories("AT&T + #1 {x} 100%", 42L, 2, 10);

        assertThat(page.page()).isEqualTo(2);
        server.verify();
    }

    @Test
    void saysWhenMorePagesFollow_andCapsThePageSize() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories?page=1&size=500"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess("[" + ADVISORY_JSON + "]", MediaType.APPLICATION_JSON)
                                .header("X-Total-Count", "1200"));

        OwnRiskAdvisoryPage page = service.getOwnRiskAdvisories(null, null, 1, 10_000);
        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(500);
        assertThat(page.totalCount()).isEqualTo(1200);
        assertThat(page.hasMore()).isTrue();
        server.verify();
    }

    @Test
    void createsWithTheDateAsYyyyMmDd() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + CALLER_JWT))
                .andExpect(jsonPath("$.orgId").value(42))
                .andExpect(jsonPath("$.type").value("SECURITY"))
                .andExpect(jsonPath("$.publishedDate").value("2026-11-30"))
                .andExpect(jsonPath("$.material").value(true))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));

        RiskAdvisory created = service.createOwnRiskAdvisory(request());

        server.verify();
        assertThat(created.title()).isEqualTo("Breach at Acme");
    }

    @Test
    void getsAndDeletesByIdUnderTheSamePath() {
        String path = BASE_URL + "/api/v1/risk-advisories/" + ID;
        server.expect(requestTo(path))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));
        server.expect(requestTo(path))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        assertThat(service.getOwnRiskAdvisory(ID).id()).isEqualTo(ID);
        assertThat(service.deleteOwnRiskAdvisory(ID)).isEqualTo("Deleted risk advisory " + ID);
        server.verify();
    }

    // A model asked to rename an advisory sends only the title; the Client API's PUT replaces every
    // field, so the
    // tool sends the others back as they are rather than clearing them.
    @Test
    void aTitleOnlyChange_sendsEveryOtherFieldBackUnchanged() {
        expectCurrentAdvisory();
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.orgId").value(42))
                .andExpect(jsonPath("$.type").value("SECURITY"))
                .andExpect(jsonPath("$.title").value("Breach at Acme, confirmed"))
                .andExpect(jsonPath("$.description").value("<p>Customer data was exposed.</p>"))
                .andExpect(jsonPath("$.publishedDate").value("2026-11-30"))
                .andExpect(jsonPath("$.material").value(true))
                .andExpect(jsonPath("$.url").value("https://intel.example.com/acme"))
                .andExpect(jsonPath("$.remediation").value("<p>Rotate keys.</p>"))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));

        service.updateOwnRiskAdvisory(
                ID, changes("Breach at Acme, confirmed", null, null, null, null, null, null));

        server.verify();
    }

    @Test
    void emptyStringsKeepTheCurrentValues() {
        expectCurrentAdvisory();
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.title").value("Breach at Acme"))
                .andExpect(jsonPath("$.description").value("<p>Customer data was exposed.</p>"))
                .andExpect(jsonPath("$.url").value("https://intel.example.com/acme"))
                .andExpect(jsonPath("$.remediation").value("<p>Rotate keys.</p>"))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));

        service.updateOwnRiskAdvisory(
                ID, new OwnRiskAdvisoryChanges(null, "", "  ", null, null, null, "", "", null));

        server.verify();
    }

    @Test
    void theClearFlagsRemoveTheDescriptionAndRemediation() {
        expectCurrentAdvisory();
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.remediation").doesNotExist())
                .andExpect(jsonPath("$.title").value("Breach at Acme"))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));

        service.updateOwnRiskAdvisory(
                ID,
                new OwnRiskAdvisoryChanges(null, null, null, true, null, null, null, null, true));

        server.verify();
    }

    @Test
    void aNewValueWithItsClearFlag_isRefusedWithoutWriting() {
        expectCurrentAdvisory();

        assertThatThrownBy(
                        () ->
                                service.updateOwnRiskAdvisory(
                                        ID,
                                        new OwnRiskAdvisoryChanges(
                                                null,
                                                null,
                                                "<p>New</p>",
                                                true,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("description");
        server.verify();
    }

    @Test
    void movingAwayFromSecurity_makesItNotMaterial_unlessMaterialIsGiven() {
        expectCurrentAdvisory();
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.type").value("LEGAL"))
                .andExpect(jsonPath("$.material").value(false))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));
        service.updateOwnRiskAdvisory(
                ID, changes(null, OwnRiskAdvisoryType.LEGAL, null, null, null, null, null));
        server.verify();

        server.reset();
        expectCurrentAdvisory();
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.type").value("SECURITY"))
                .andExpect(jsonPath("$.material").value(false))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));
        service.updateOwnRiskAdvisory(ID, changes(null, null, null, null, false, null, null));
        server.verify();
    }

    private void expectCurrentAdvisory() {
        server.expect(requestTo(BASE_URL + "/api/v1/risk-advisories/" + ID))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer " + CALLER_JWT))
                .andRespond(withSuccess(CURRENT_ADVISORY_JSON, MediaType.APPLICATION_JSON));
    }

    private static OwnRiskAdvisoryChanges changes(
            String title,
            OwnRiskAdvisoryType type,
            String description,
            LocalDate publishedDate,
            Boolean material,
            String url,
            String remediation) {
        return new OwnRiskAdvisoryChanges(
                type, title, description, null, publishedDate, material, url, remediation, null);
    }

    private static OwnRiskAdvisoryRequest request() {
        return new OwnRiskAdvisoryRequest(
                42L,
                OwnRiskAdvisoryType.SECURITY,
                "Breach at Acme",
                "Customer data was exposed.",
                LocalDate.of(2026, 11, 30),
                true,
                "https://intel.example.com/acme",
                null);
    }
}
