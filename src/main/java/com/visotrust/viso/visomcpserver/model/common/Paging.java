/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.common;

import jakarta.annotation.Nullable;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;

/**
 * The page a tool was asked for, within the API's limits, and how to read the page the API sends
 * back: the items in the body and the total in the {@code X-Total-Count} header.
 *
 * @param page zero-based page number
 * @param size page size
 */
public record Paging(int page, int size) {

    private static final String TOTAL_COUNT_HEADER = "X-Total-Count";

    /** A missing or negative page is the first; a missing or non-positive size is the default. */
    public static Paging of(
            @Nullable Integer page, @Nullable Integer size, int defaultSize, int maxSize) {
        return new Paging(
                page == null || page < 0 ? 0 : page,
                size == null || size < 1 ? defaultSize : Math.min(size, maxSize));
    }

    public void addTo(MultiValueMap<String, String> queryParams) {
        queryParams.add("page", String.valueOf(page));
        queryParams.add("size", String.valueOf(size));
    }

    public <T> Result<T> read(ResponseEntity<List<T>> response) {
        List<T> items = response.getBody() == null ? List.of() : response.getBody();
        String totalCountHeader = response.getHeaders().getFirst(TOTAL_COUNT_HEADER);
        if (totalCountHeader == null) {
            throw new IllegalStateException(
                    "The VISO TRUST API sent no " + TOTAL_COUNT_HEADER + " header");
        }
        long totalCount = Long.parseLong(totalCountHeader);
        long offset = (long) page * size;
        return new Result<>(totalCount, page, size, offset + items.size() < totalCount, items);
    }

    /**
     * One page of results.
     *
     * @param totalCount total number of matches, across all pages
     * @param page zero-based page number returned
     * @param size page size requested
     * @param hasMore true when more matches exist beyond this page
     * @param items the matches on this page
     */
    public record Result<T>(long totalCount, int page, int size, boolean hasMore, List<T> items) {}
}
