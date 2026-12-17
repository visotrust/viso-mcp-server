/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.relationship;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.visotrust.viso.visomcpserver.config.ApiClientConfig;
import com.visotrust.viso.visomcpserver.model.relationship.Relationship;
import com.visotrust.viso.visomcpserver.model.relationship.RelationshipCreateInput;
import com.visotrust.viso.visomcpserver.service.ApiService;
import java.lang.reflect.Method;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.util.json.schema.JsonSchemaGenerator;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class RelationshipServiceCreateTest {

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
    void createsARelationshipWithItsHomepage() {
        expectCreateRequestWithHomepage(Matchers.equalTo("https://acme.example"));

        Relationship relationship = service.createRelationship(input("https://acme.example"));

        assertThat(relationship.id()).isEqualTo(7L);
    }

    @Test
    void createsARelationshipWithoutAHomepage() {
        expectCreateRequestWithHomepage(Matchers.nullValue());

        Relationship relationship = service.createRelationship(input(null));

        assertThat(relationship.id()).isEqualTo(7L);
    }

    @Test
    void sendsABlankHomepageAsAbsent() {
        expectCreateRequestWithHomepage(Matchers.nullValue());

        service.createRelationship(input("  "));
    }

    @Test
    void toolSchemaLetsTheModelLeaveOutTheHomepage() throws NoSuchMethodException {
        Method createRelationship =
                RelationshipService.class.getMethod(
                        "createRelationship", RelationshipCreateInput.class);

        JsonNode inputSchema =
                JsonMapper.shared()
                        .readTree(JsonSchemaGenerator.generateForMethodInput(createRelationship))
                        .at("/properties/request");

        assertThat(inputSchema.get("required").valueStream().map(JsonNode::asString))
                .contains("name", "businessOwnerEmail")
                .doesNotContain("homepage");
    }

    private void expectCreateRequestWithHomepage(Matcher<? super String> homepageMatcher) {
        server.expect(requestTo(BASE_URL + "/api/v1/relationships"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.name").value("Acme"))
                .andExpect(jsonPath("$.homepage").value(homepageMatcher))
                .andRespond(
                        withSuccess("{\"id\": 7, \"name\": \"Acme\"}", MediaType.APPLICATION_JSON));
    }

    private static RelationshipCreateInput input(String homepage) {
        return new RelationshipCreateInput(
                "Acme", homepage, null, null, null, null, null, "owner@example.test", null, null);
    }
}
