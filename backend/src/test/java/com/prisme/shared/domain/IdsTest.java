package com.prisme.shared.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdsTest {

    private static final int RFC_9562_VARIANT = 2;
    private static final int VERSION_7 = 7;

    @Test
    void createsVersion7Uuids() {
        UUID id = Ids.newId();

        assertThat(id.version()).isEqualTo(VERSION_7);
        assertThat(id.variant()).isEqualTo(RFC_9562_VARIANT);
    }

    @Test
    void identifiersCreatedLaterSortAfterEarlierOnes() throws InterruptedException {
        List<UUID> ids = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            ids.add(Ids.newId());
            Thread.sleep(2);
        }

        assertThat(ids).isSortedAccordingTo((a, b) -> a.toString().compareTo(b.toString()));
    }
}
