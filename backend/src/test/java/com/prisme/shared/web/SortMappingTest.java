package com.prisme.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

class SortMappingTest {

    private final SortMapping mapping = SortMapping.of(Map.of("amount", "claimedAmount.amount"));

    @Test
    void translatesApiPropertiesToEntityProperties() {
        Pageable translated = mapping.translate(PageRequest.of(1, 20, Sort.by(Sort.Direction.DESC, "amount")));

        assertThat(translated.getPageNumber()).isEqualTo(1);
        assertThat(translated.getSort().getOrderFor("claimedAmount.amount"))
                .isNotNull()
                .extracting(Sort.Order::getDirection)
                .isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void rejectsPropertiesThatAreNotWhitelisted() {
        assertThatThrownBy(() -> mapping.translate(PageRequest.of(0, 20, Sort.by("customerId"))))
                .isInstanceOf(InvalidQueryParameterException.class)
                .hasMessageContaining("customerId");
    }
}
