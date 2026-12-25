package com.prisme.shared.web;

import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Translates the sort properties exposed by the API into entity property paths.
 * Only whitelisted properties are accepted, so clients cannot sort by arbitrary (or non existing) attributes.
 */
public final class SortMapping {

    private final Map<String, String> apiToEntityProperty;

    private SortMapping(Map<String, String> apiToEntityProperty) {
        this.apiToEntityProperty = Map.copyOf(apiToEntityProperty);
    }

    public static SortMapping of(Map<String, String> apiToEntityProperty) {
        return new SortMapping(apiToEntityProperty);
    }

    public Pageable translate(Pageable pageable) {
        Sort translated = Sort.by(pageable.getSort().stream()
                .map(order -> order.withProperty(entityProperty(order.getProperty())))
                .toList());
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), translated);
    }

    private String entityProperty(String apiProperty) {
        String entityProperty = apiToEntityProperty.get(apiProperty);
        if (entityProperty == null) {
            throw new InvalidQueryParameterException("Le tri par « %s » n’est pas possible. Propriétés acceptées : %s"
                    .formatted(apiProperty, apiToEntityProperty.keySet()));
        }
        return entityProperty;
    }
}
