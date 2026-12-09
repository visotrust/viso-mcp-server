/* Copyright (c) 2025 VISO TRUST */
package com.visotrust.viso.visomcpserver.model.common;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/** The paging every tool that lists a page of results shares. */
class PagingTest {

    @Test
    void defaultsAMissingOrNegativePage_andKeepsTheSizeWithinTheLimit() {
        assertThat(Paging.of(null, null, 100, 500)).isEqualTo(new Paging(0, 100));
        assertThat(Paging.of(-1, 0, 100, 500)).isEqualTo(new Paging(0, 100));
        assertThat(Paging.of(3, 10_000, 100, 500)).isEqualTo(new Paging(3, 500));
    }

    @Test
    void saysWhetherMoreFollowThisPage() {
        assertThat(new Paging(1, 2).read(page(List.of("c", "d"), "5")).hasMore()).isTrue();
        assertThat(new Paging(2, 2).read(page(List.of("e"), "5")).hasMore()).isFalse();
    }

    @Test
    void readsAMissingBodyAsAnEmptyPage() {
        Paging.Result<String> result = new Paging(0, 100).read(page(null, "0"));

        assertThat(result.items()).isEmpty();
        assertThat(result.hasMore()).isFalse();
    }

    @Test
    void refusesAResponseWithoutATotal() {
        assertThatThrownBy(
                        () ->
                                new Paging(0, 100)
                                        .read(new ResponseEntity<>(List.of("a"), HttpStatus.OK)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("X-Total-Count");
    }

    private static ResponseEntity<List<String>> page(List<String> items, String totalCount) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-Total-Count", totalCount);
        return new ResponseEntity<>(items, headers, HttpStatus.OK);
    }
}
