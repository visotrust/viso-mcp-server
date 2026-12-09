/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryChanges;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryPage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryRequest;
import com.visotrust.viso.visomcpserver.model.riskadvisory.OwnRiskAdvisoryType;
import com.visotrust.viso.visomcpserver.model.riskadvisory.RiskAdvisory;
import com.visotrust.viso.visomcpserver.service.ApiService;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.util.UriComponentsBuilder;

@Validated
@Service
public class RiskAdvisoryService {

    private static final String OWN_RISK_ADVISORIES_API_PATH = "/api/v1/risk-advisories";
    private static final String TOTAL_COUNT_HEADER = "X-Total-Count";
    static final int DEFAULT_OWN_PAGE_SIZE = 100;
    static final int MAX_OWN_PAGE_SIZE = 500;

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
                    "Get one page of the risk advisories your organization created for itself, most recently published first. "
                            + "Only your organization can see these. totalCount is the full number of matches; "
                            + "when hasMore is true, request the next page or narrow the filters rather than "
                            + "presenting the list as complete.")
    public OwnRiskAdvisoryPage getOwnRiskAdvisories(
            @ToolParam(required = false, description = "Words to find in the title and description")
                    @Nullable
                    String search,
            @ToolParam(
                            required = false,
                            description = "Only advisories about this organization, by its id")
                    @Nullable
                    Long orgId,
            @ToolParam(required = false, description = "Zero-based page number (default 0)")
                    @Nullable
                    Integer page,
            @ToolParam(
                            required = false,
                            description =
                                    "Number of advisories per page (default "
                                            + DEFAULT_OWN_PAGE_SIZE
                                            + ", max "
                                            + MAX_OWN_PAGE_SIZE
                                            + ")")
                    @Nullable
                    Integer size) {
        int pageNumber = page == null || page < 0 ? 0 : page;
        int pageSize =
                size == null || size < 1
                        ? DEFAULT_OWN_PAGE_SIZE
                        : Math.min(size, MAX_OWN_PAGE_SIZE);
        UriComponentsBuilder uri = UriComponentsBuilder.fromPath(OWN_RISK_ADVISORIES_API_PATH);
        if (StringUtils.hasText(search)) {
            uri.queryParam("search", search);
        }
        if (orgId != null) {
            uri.queryParam("orgId", orgId);
        }
        uri.queryParam("page", pageNumber).queryParam("size", pageSize);
        ResponseEntity<List<RiskAdvisory>> response =
                apiService.getForEntity(
                        uri.build().toUriString(), new ParameterizedTypeReference<>() {});
        List<RiskAdvisory> advisories = response.getBody() == null ? List.of() : response.getBody();
        long totalCount = Long.parseLong(response.getHeaders().getFirst(TOTAL_COUNT_HEADER));
        long offset = (long) pageNumber * pageSize;
        return new OwnRiskAdvisoryPage(
                totalCount,
                pageNumber,
                pageSize,
                offset + advisories.size() < totalCount,
                advisories);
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
                    "Change a risk advisory your organization created. Give only the fields to change: any "
                            + "left out, or empty, keep their current value. To remove the description or "
                            + "remediation, set clearDescription or clearRemediation. The organization it is about "
                            + "can't change: to cover another organization, create a new advisory.")
    public RiskAdvisory updateOwnRiskAdvisory(
            @ToolParam(description = "The id of the risk advisory") UUID id,
            @Valid OwnRiskAdvisoryChanges changes) {
        RiskAdvisory current = getOwnRiskAdvisory(id);
        return apiService.put(
                OWN_RISK_ADVISORIES_API_PATH + "/" + id,
                withChanges(current, changes),
                RiskAdvisory.class);
    }

    /**
     * The full request the Client API's PUT replaces the advisory with: its current values, with
     * the changes applied. A model asked to change one field would otherwise have to send every
     * other one back unchanged.
     */
    static OwnRiskAdvisoryRequest withChanges(
            RiskAdvisory current, OwnRiskAdvisoryChanges changes) {
        OwnRiskAdvisoryType type =
                changes.type() != null
                        ? changes.type()
                        : OwnRiskAdvisoryType.valueOf(current.type());
        return new OwnRiskAdvisoryRequest(
                current.vendorOrgId(),
                type,
                changedOr(changes.title(), current.title()),
                changedOrCleared(
                        changes.description(),
                        changes.clearDescription(),
                        current.description(),
                        "description"),
                changes.publishedDate() != null ? changes.publishedDate() : current.publishedDate(),
                changes.material() != null
                        ? changes.material()
                        : type == OwnRiskAdvisoryType.SECURITY && current.material(),
                changedOr(changes.url(), current.url()),
                changedOrCleared(
                        changes.remediation(),
                        changes.clearRemediation(),
                        current.remediation(),
                        "remediation"));
    }

    private static String changedOr(@Nullable String change, String current) {
        return StringUtils.hasText(change) ? change : current;
    }

    @Nullable
    private static String changedOrCleared(
            @Nullable String change,
            @Nullable Boolean clear,
            @Nullable String current,
            String field) {
        boolean clearIt = Boolean.TRUE.equals(clear);
        if (clearIt && StringUtils.hasText(change)) {
            throw new IllegalArgumentException(
                    "Either give a new " + field + " or clear it, not both.");
        }
        if (clearIt) {
            return null;
        }
        return StringUtils.hasText(change) ? change : current;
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
