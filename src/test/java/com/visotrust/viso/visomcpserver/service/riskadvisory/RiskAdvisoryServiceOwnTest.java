/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.visotrust.viso.visomcpserver.config.ApiClientConfig;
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
    void getsUpdatesAndDeletesByIdUnderTheSamePath() {
        String path = BASE_URL + "/api/v1/risk-advisories/" + ID;
        server.expect(requestTo(path))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));
        server.expect(requestTo(path))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(jsonPath("$.title").value("Breach at Acme"))
                .andRespond(withSuccess(ADVISORY_JSON, MediaType.APPLICATION_JSON));
        server.expect(requestTo(path))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withNoContent());

        assertThat(service.getOwnRiskAdvisory(ID).id()).isEqualTo(ID);
        assertThat(service.updateOwnRiskAdvisory(ID, request()).id()).isEqualTo(ID);
        assertThat(service.deleteOwnRiskAdvisory(ID)).isEqualTo("Deleted risk advisory " + ID);
        server.verify();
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
