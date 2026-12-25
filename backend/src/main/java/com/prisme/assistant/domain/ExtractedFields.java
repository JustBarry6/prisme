package com.prisme.assistant.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Key data the assistant found in the claim and its documents. Every field is optional.
 */
@Embeddable
public record ExtractedFields(
        @Column(name = "extracted_incident_date") LocalDate incidentDate,
        @Column(name = "extracted_amount") BigDecimal amount,
        @Column(name = "extracted_damage_type") String damageType) {}
