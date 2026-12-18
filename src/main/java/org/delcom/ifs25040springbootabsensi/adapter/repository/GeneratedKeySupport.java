package org.delcom.ifs25040springbootabsensi.adapter.repository;

import org.springframework.jdbc.support.KeyHolder;

import java.util.Optional;

final class GeneratedKeySupport {
    private GeneratedKeySupport() {}

    static Number requiredId(KeyHolder keyHolder, String entityName) {
        return Optional.ofNullable(keyHolder.getKeys())
                .map(keys -> keys.get("id"))
                .filter(Number.class::isInstance)
                .map(Number.class::cast)
                .orElseThrow(() -> new IllegalStateException(
                        "Database did not return an ID for the " + entityName + "."
                ));
    }
}
