/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class ApiService {

    private final Logger log = LoggerFactory.getLogger(ApiService.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;
    private final String apiToken;

    public ApiService(
            RestTemplate restTemplate,
            @Value("${visotrust.api.base-url}") String baseUrl,
            @Value("${visotrust.api.token:#{null}}") String apiToken) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
        this.apiToken = apiToken;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();

        // Extract JWT token from Spring Security context, or fallback to static token
        String tokenToUse = extractJwtFromSecurityContext();
        if (tokenToUse == null) {
            tokenToUse = apiToken;
            log.info("No JWT token found in security context, using static API token");
        } else {
            log.info("Using JWT token from security context");
        }

        headers.set("Authorization", "Bearer " + tokenToUse);
        return headers;
    }

    /**
     * Extracts JWT token from Spring Security context.
     *
     * @return JWT token if available in security context, null otherwise
     */
    private String extractJwtFromSecurityContext() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getCredentials() instanceof String) {
                return (String) authentication.getCredentials();
            }
        } catch (Exception e) {
            log.debug("Failed to extract JWT from security context: {}", e.getMessage());
        }
        return null;
    }

    public <T> T get(String path, Class<T> responseType) {
        HttpEntity<?> entity = new HttpEntity<>(createHeaders());
        ResponseEntity<T> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.GET, entity, responseType);
        return response.getBody();
    }

    public <R> R get(String path, ParameterizedTypeReference<R> responseType) {
        HttpEntity<?> entity = new HttpEntity<>(createHeaders());
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.GET, entity, responseType);
        return response.getBody();
    }

    public <T> List<T> getList(String path, Class<T> elementType) {
        HttpEntity<?> entity = new HttpEntity<>(createHeaders());
        ResponseEntity<List<T>> response =
                restTemplate.exchange(
                        baseUrl + path,
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<>() {});
        return response.getBody();
    }

    /**
     * GET with query parameters, returning the full response, for endpoints that report paging in
     * headers.
     */
    public <R> ResponseEntity<R> getForEntity(
            String path,
            MultiValueMap<String, String> queryParams,
            ParameterizedTypeReference<R> responseType) {
        HttpEntity<?> entity = new HttpEntity<>(createHeaders());
        return restTemplate.exchange(uri(path, queryParams), HttpMethod.GET, entity, responseType);
    }

    /**
     * POST with query parameters, returning the full response, for endpoints that report paging in
     * headers.
     */
    public <T, R> ResponseEntity<R> postForEntity(
            String path,
            MultiValueMap<String, String> queryParams,
            T request,
            ParameterizedTypeReference<R> responseType) {
        HttpEntity<T> entity = new HttpEntity<>(request, createHeaders());
        return restTemplate.exchange(uri(path, queryParams), HttpMethod.POST, entity, responseType);
    }

    /**
     * The API URL for the path, with every query parameter value encoded in full, so free text such
     * as {@code AT&T}, {@code +}, {@code #} or {@code {x}} reaches the API as typed. A {@link URI}
     * is sent as it is, where a string would be parsed again as a URI template.
     */
    URI uri(String path, MultiValueMap<String, String> queryParams) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + path);
        Map<String, String> values = new HashMap<>();
        queryParams.forEach(
                (name, nameValues) ->
                        nameValues.forEach(
                                value -> {
                                    String variable = "v" + values.size();
                                    values.put(variable, value);
                                    builder.queryParam(name, "{" + variable + "}");
                                }));
        return builder.encode().buildAndExpand(values).toUri();
    }

    public <T, R> R post(String path, T request, Class<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.POST, entity, responseType);
        return response.getBody();
    }

    public <T, R> R post(String path, T request, ParameterizedTypeReference<R> responseType) {
        return postForEntity(path, request, responseType).getBody();
    }

    /** POST returning the full response, for endpoints that report paging in headers. */
    public <T, R> ResponseEntity<R> postForEntity(
            String path, T request, ParameterizedTypeReference<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        return restTemplate.exchange(baseUrl + path, HttpMethod.POST, entity, responseType);
    }

    public <R> R postMultipart(String path, MultiValueMap<String, ?> parts, Class<R> responseType) {
        HttpHeaders headers = createHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, ?>> entity = new HttpEntity<>(parts, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.POST, entity, responseType);
        return response.getBody();
    }

    public <T, R> R put(String path, T request, Class<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.PUT, entity, responseType);
        return response.getBody();
    }

    public <T, R> R put(String path, T request, ParameterizedTypeReference<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.PUT, entity, responseType);
        return response.getBody();
    }

    public <T, R> R patch(String path, T request, Class<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.PATCH, entity, responseType);
        return response.getBody();
    }

    public <T, R> R patch(String path, T request, ParameterizedTypeReference<R> responseType) {
        HttpHeaders headers = createHeaders();
        HttpEntity<T> entity = new HttpEntity<>(request, headers);
        ResponseEntity<R> response =
                restTemplate.exchange(baseUrl + path, HttpMethod.PATCH, entity, responseType);
        return response.getBody();
    }

    public void delete(String path) {
        HttpHeaders headers = createHeaders();
        HttpEntity<?> entity = new HttpEntity<>(headers);
        restTemplate.exchange(baseUrl + path, HttpMethod.DELETE, entity, Void.class);
    }
}
