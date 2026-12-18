/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.service.riskadvisory;

import com.visotrust.viso.visomcpserver.model.common.Paging;
import com.visotrust.viso.visomcpserver.model.riskadvisory.AdvisoryStatus;
import com.visotrust.viso.visomcpserver.model.riskadvisory.AdvisoryStatusRequest;
import com.visotrust.viso.visomcpserver.model.riskadvisory.AdvisoryTriage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.TriagedRiskAdvisory;
import com.visotrust.viso.visomcpserver.model.riskadvisory.TriagedRiskAdvisoryPage;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponse;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponseDetail;
import com.visotrust.viso.visomcpserver.model.riskadvisory.VendorResponsePage;
import com.visotrust.viso.visomcpserver.service.ApiService;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;

/**
 * The tools for an organization's triage of risk advisories, and for the vendors it asked about
 * them. Asking, reminding and removing vendors stay in the VISO TRUST app: nothing here sends
 * anything to a vendor.
 */
@Validated
@Service
public class RiskAdvisoryTriageService {

    private static final String RISK_ADVISORIES_API_PATH = "/api/v1/risk-advisories";
    static final int DEFAULT_PAGE_SIZE = 100;
    static final int MAX_PAGE_SIZE = 500;

    private static final String PAGE_DESCRIPTION = "Zero-based page number (default 0)";
    private static final String SIZE_DESCRIPTION =
            " per page (default " + DEFAULT_PAGE_SIZE + ", max " + MAX_PAGE_SIZE + ")";

    private final ApiService apiService;

    public RiskAdvisoryTriageService(ApiService apiService) {
        this.apiService = apiService;
    }

    @Tool(
            name = "get_triaged_risk_advisories",
            description =
                    "Get one page of every risk advisory your organization can see, VISO TRUST's and its "
                            + "own, vulnerabilities included, most recently published first. Each comes with "
                            + "your organization's status for it (NEEDS_EVALUATION, "
                            + "REQUESTING_VENDOR_RESPONSES, RESOLVED or NOT_RELEVANT), whether that status "
                            + "was set automatically because nobody has picked one, its assignee, and how many "
                            + "of the vendors asked about it have responded. totalCount is the full number of "
                            + "matches; when hasMore is true, request the next page or narrow the statuses "
                            + "rather than presenting the list as complete.")
    public TriagedRiskAdvisoryPage getTriagedRiskAdvisories(
            @ToolParam(
                            required = false,
                            description =
                                    "Only advisories with one of these statuses; all of them when left out")
                    @Nullable
                    List<AdvisoryStatus> statuses,
            @ToolParam(required = false, description = PAGE_DESCRIPTION) @Nullable Integer page,
            @ToolParam(required = false, description = "Number of advisories" + SIZE_DESCRIPTION)
                    @Nullable
                    Integer size) {
        Paging paging = Paging.of(page, size, DEFAULT_PAGE_SIZE, MAX_PAGE_SIZE);
        MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
        statusFilter(statuses).forEach(status -> queryParams.add("status", status));
        paging.addTo(queryParams);
        ResponseEntity<List<TriagedRiskAdvisory>> response =
                apiService.getForEntity(
                        RISK_ADVISORIES_API_PATH + "/triage",
                        queryParams,
                        new ParameterizedTypeReference<>() {});
        return new TriagedRiskAdvisoryPage(paging.read(response));
    }

    /** The statuses to send, each once. */
    static List<String> statusFilter(@Nullable List<AdvisoryStatus> statuses) {
        if (statuses == null) {
            return List.of();
        }
        return statuses.stream().filter(Objects::nonNull).distinct().map(Enum::name).toList();
    }

    @Tool(
            name = "get_risk_advisory_triage",
            description =
                    "Get your organization's triage of one risk advisory: its status, whether that status "
                            + "was set automatically, its assignee and its subscribers.")
    public AdvisoryTriage getRiskAdvisoryTriage(
            @ToolParam(description = "The id of the risk advisory") UUID id) {
        return apiService.get(triagePath(id), AdvisoryTriage.class);
    }

    @Tool(
            name = "set_risk_advisory_status",
            description =
                    "Change your organization's status for a risk advisory. Any advisory can be closed as "
                            + "RESOLVED or NOT_RELEVANT, which also closes its vendors' requests to answers "
                            + "and changes. To reopen a closed advisory, set REQUESTING_VENDOR_RESPONSES if "
                            + "vendors were asked about it and NEEDS_EVALUATION if not; the other is refused. "
                            + "An open advisory moves to REQUESTING_VENDOR_RESPONSES only when vendors are "
                            + "asked about it in the VISO TRUST app, and then stays there until it is closed: "
                            + "a change from one open status to the other is refused. Setting the status it "
                            + "already has changes nothing. Only your organization's admins and "
                            + "the advisory's assignee can change it, going by the role the token's user has "
                            + "now. Returns the triage as it stands afterwards.")
    public AdvisoryTriage setRiskAdvisoryStatus(
            @ToolParam(description = "The id of the risk advisory") UUID id,
            @ToolParam(description = "The status to set") @NotNull AdvisoryStatus status) {
        return apiService.put(
                triagePath(id) + "/status",
                new AdvisoryStatusRequest(status),
                AdvisoryTriage.class);
    }

    @Tool(
            name = "get_risk_advisory_vendor_responses",
            description =
                    "Get one page of the vendors your organization asked whether a risk advisory affects "
                            + "them, in the order they were asked. Each comes with its relationship id, where "
                            + "its response stands (NO_RESPONSE, COULD_NOT_SEND, NOT_AFFECTED, "
                            + "AFFECTED_REMEDIATED, AFFECTED_REMEDIATING or STILL_INVESTIGATING), its due date, "
                            + "whether it is overdue, and its current answer. A vendor whose relationship was "
                            + "archived before it answered is marked withdrawn. totalCount is the full number "
                            + "of vendors asked; when hasMore is true, request the next page rather than "
                            + "presenting the list as complete.")
    public VendorResponsePage getRiskAdvisoryVendorResponses(
            @ToolParam(description = "The id of the risk advisory") UUID id,
            @ToolParam(required = false, description = PAGE_DESCRIPTION) @Nullable Integer page,
            @ToolParam(required = false, description = "Number of vendors" + SIZE_DESCRIPTION)
                    @Nullable
                    Integer size) {
        Paging paging = Paging.of(page, size, DEFAULT_PAGE_SIZE, MAX_PAGE_SIZE);
        MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>();
        paging.addTo(queryParams);
        ResponseEntity<List<VendorResponse>> response =
                apiService.getForEntity(
                        vendorResponsesPath(id),
                        queryParams,
                        new ParameterizedTypeReference<>() {});
        return new VendorResponsePage(paging.read(response));
    }

    @Tool(
            name = "get_risk_advisory_vendor_response",
            description =
                    "Get one vendor's response to a risk advisory: its current answer, every version it "
                            + "submitted, oldest first, and the evidence files it submitted. The files are "
                            + "attachments on your organization's relationship with the vendor.")
    public VendorResponseDetail getRiskAdvisoryVendorResponse(
            @ToolParam(description = "The id of the risk advisory") UUID id,
            @ToolParam(
                            description =
                                    "Your organization's relationship with the vendor, as "
                                            + "get_risk_advisory_vendor_responses gives it")
                    Long relationshipId) {
        return apiService.get(
                vendorResponsesPath(id) + "/" + relationshipId, VendorResponseDetail.class);
    }

    private static String triagePath(UUID id) {
        return RISK_ADVISORIES_API_PATH + "/" + id + "/triage";
    }

    private static String vendorResponsesPath(UUID id) {
        return RISK_ADVISORIES_API_PATH + "/" + id + "/vendor-responses";
    }
}
