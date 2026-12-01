package com.planit.api.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

class PageQueryTest {

    @Test
    void hasSearchIsFalseForNullAndEmptyText() {
        assertThat(new PageQuery(null, 10, 0).hasSearch()).isFalse();
        assertThat(new PageQuery("", 10, 0).hasSearch()).isFalse();
    }

    @Test
    void hasSearchIsTrueForAnyText() {
        assertThat(new PageQuery("rio", 10, 0).hasSearch()).isTrue();
    }

    @Test
    void toPageRequestDividesSkipByTake() {
        assertThat(new PageQuery("", 10, 20).toPageRequest()).isEqualTo(PageRequest.of(2, 10));
        assertThat(new PageQuery("", 5, 0).toPageRequest()).isEqualTo(PageRequest.of(0, 5));
    }
}
