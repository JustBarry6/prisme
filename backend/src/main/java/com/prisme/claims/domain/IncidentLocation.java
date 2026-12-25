package com.prisme.claims.domain;

import jakarta.persistence.Embeddable;
import java.util.Objects;

/**
 * Where the damage happened.
 *
 * @param country ISO 3166-1 alpha-2 country code
 */
@Embeddable
public record IncidentLocation(String street, String postalCode, String city, String country) {

    public IncidentLocation {
        Objects.requireNonNull(postalCode, "postal code must not be null");
        Objects.requireNonNull(city, "city must not be null");
        Objects.requireNonNull(country, "country must not be null");
    }
}
