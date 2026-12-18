/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.riskadvisory;

import com.visotrust.viso.visomcpserver.model.common.Paging;
import java.util.List;

/**
 * One page of the vendors asked about a risk advisory.
 *
 * @param totalCount total number of vendors asked, across all pages
 * @param page zero-based page number returned
 * @param size page size requested
 * @param hasMore true when more vendors exist beyond this page
 */
public record VendorResponsePage(
        long totalCount, int page, int size, boolean hasMore, List<VendorResponse> vendors) {

    public VendorResponsePage(Paging.Result<VendorResponse> result) {
        this(result.totalCount(), result.page(), result.size(), result.hasMore(), result.items());
    }
}
