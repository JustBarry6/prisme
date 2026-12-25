package com.prisme.shared.domain;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Generates time ordered UUIDs (version 7, RFC 9562) for entity identifiers.
 *
 * <p>Random UUIDs (version 4) are inserted at random positions of a B-tree index, which fragments primary key indexes
 * and hurts insert performance. Version 7 UUIDs start with a millisecond timestamp, so new rows are appended at the
 * end of the index like with a sequence, while identifiers can still be created in the application before the
 * entity is saved (needed to publish events and to build storage keys).
 */
public final class Ids {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final long TIMESTAMP_MASK = 0xFFFF_FFFF_FFFFL;
    private static final int TIMESTAMP_SHIFT = 16;
    private static final long VERSION_7 = 0x7000L;
    private static final long RAND_A_MASK = 0x0FFFL;
    private static final long VARIANT_RFC_9562 = 0x8000_0000_0000_0000L;
    private static final long RAND_B_MASK = 0x3FFF_FFFF_FFFF_FFFFL;

    private Ids() {}

    public static UUID newId() {
        long timestamp = System.currentTimeMillis() & TIMESTAMP_MASK;
        long mostSignificant = (timestamp << TIMESTAMP_SHIFT) | VERSION_7 | (RANDOM.nextLong() & RAND_A_MASK);
        long leastSignificant = VARIANT_RFC_9562 | (RANDOM.nextLong() & RAND_B_MASK);
        return new UUID(mostSignificant, leastSignificant);
    }
}
