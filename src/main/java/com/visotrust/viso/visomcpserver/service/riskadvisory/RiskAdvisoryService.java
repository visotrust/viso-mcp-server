/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryRequest;
import com.visotrust.viso.visomcpserver.model.riskadvisory.RiskAdvisory;
import com.visotrust.viso.visomcpserver.service.ApiService;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.util.UriComponentsBuilder;

@Validated
@Service
public class RiskAdvisoryService {

    private static final String OWN_RISK_ADVISORIES_API_PATH = "/api/v1/risk-advisories";

    private final ApiService apiService;

    public RiskAdvisoryService(ApiService apiService) {
        this.apiService = apiService;
    }

    @Tool(
            name = "get_risk_advisories_by_vendor",
            description =
                    "Get all risk advisories (security incidents, breaches, vulnerabilities, legal, financial and "
                            + "other risk events) published for a vendor, by vendor id.")
    public List<RiskAdvisory> getRiskAdvisoriesByVendor(
            @ToolParam(description = "The vendor's id (vendorId / vendorOrgId)") Long vendorId) {
        return apiService.getList(
                String.format("/api/v1/vendors/%d/risk-advisories", vendorId), RiskAdvisory.class);
    }

    @Tool(
            name = "get_risk_advisories_by_relationship",
            description =
                    "Get all risk advisories for the vendor of one of the organization's relationships, by relationship id.")
    public List<RiskAdvisory> getRiskAdvisoriesByRelationship(
            @ToolParam(description = "The id of the relationship") Long id) {
        return apiService.getList(
                String.format("/api/v1/relationships/%d/risk-advisories", id), RiskAdvisory.class);
    }

    @Tool(
            name = "get_own_risk_advisories",
            description =
                    "Get the risk advisories your organization created for itself, newest first. Only your "
                            + "organization can see these.")
    public List<RiskAdvisory> getOwnRiskAdvisories(
            @ToolParam(required = false, description = "Words to find in the title and description")
                    @Nullable
                    String search,
            @ToolParam(
                            required = false,
                            description = "Only advisories about this organization, by its id")
                    @Nullable
                    Long orgId) {
        UriComponentsBuilder uri = UriComponentsBuilder.fromPath(OWN_RISK_ADVISORIES_API_PATH);
        if (StringUtils.hasText(search)) {
            uri.queryParam("search", search);
        }
        if (orgId != null) {
            uri.queryParam("orgId", orgId);
        }
        return apiService.getList(uri.build().toUriString(), RiskAdvisory.class);
    }

    @Tool(
            name = "get_own_risk_advisory",
            description = "Get one of the risk advisories your organization created, by its id")
    public RiskAdvisory getOwnRiskAdvisory(
            @ToolParam(description = "The id of the risk advisory") UUID id) {
        return apiService.get(OWN_RISK_ADVISORIES_API_PATH + "/" + id, RiskAdvisory.class);
    }

    @Tool(
            name = "create_own_risk_advisory",
            description =
                    "Create a risk advisory that only your organization can see. It appears alongside VISO "
                            + "TRUST's advisories in your lists, and the organization it is about does not see it. "
                            + "VULNERABILITY advisories can't be created this way.")
    public RiskAdvisory createOwnRiskAdvisory(@Valid OwnRiskAdvisoryRequest request) {
        return apiService.post(OWN_RISK_ADVISORIES_API_PATH, request, RiskAdvisory.class);
    }

    @Tool(
            name = "update_own_risk_advisory",
            description =
                    "Replace a risk advisory your organization created. Every field is replaced with the "
                            + "request; optional fields left out are cleared. orgId can't change: to cover another "
                            + "organization, create a new advisory.")
    public RiskAdvisory updateOwnRiskAdvisory(
            @ToolParam(description = "The id of the risk advisory") UUID id,
            @Valid OwnRiskAdvisoryRequest request) {
        return apiService.put(OWN_RISK_ADVISORIES_API_PATH + "/" + id, request, RiskAdvisory.class);
    }

    @Tool(
            name = "delete_own_risk_advisory",
            description =
                    "Permanently delete a risk advisory your organization created, with its comments and "
                            + "impact report. This cannot be undone.")
    public String deleteOwnRiskAdvisory(
            @ToolParam(description = "The id of the risk advisory") UUID id) {
        apiService.delete(OWN_RISK_ADVISORIES_API_PATH + "/" + id);
        return "Deleted risk advisory " + id;
    }
}
