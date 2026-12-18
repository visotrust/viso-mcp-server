/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import com.visotrust.viso.visomcpserver.model.common.Paging;
import java.util.List;

/**
 * One page of the risk advisories an organization can see, with its triage of each.
 *
 * @param totalCount total number of matching advisories, across all pages
 * @param page zero-based page number returned
 * @param size page size requested
 * @param hasMore true when more matching advisories exist beyond this page
 */
public record TriagedRiskAdvisoryPage(
        long totalCount,
        int page,
        int size,
        boolean hasMore,
        List<TriagedRiskAdvisory> advisories) {

    public TriagedRiskAdvisoryPage(Paging.Result<TriagedRiskAdvisory> result) {
        this(result.totalCount(), result.page(), result.size(), result.hasMore(), result.items());
    }
}
