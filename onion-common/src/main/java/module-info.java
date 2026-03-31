/**
 * Generic contracts and base implementations shared across all business modules.
 *
 * This module has no Spring dependency — it is a plain Java library.
 * Every package it exports is free of framework imports so that any
 * module (Spring Boot, Quarkus, plain Java) can depend on it.
 *
 * Packages opened to spring.core/spring.beans allow Spring to inspect the
 * base-class hierarchy of beans defined in dependent modules (e.g. resolving
 * generic type arguments on GenericCouchbaseRepo subclasses).
 */
module onion.common {

    // ── Domain contracts ──────────────────────────────────────────────────────
    exports com.example.onion.domain.common;

    // ── Application ports ─────────────────────────────────────────────────────
    exports com.example.onion.application.common;

    // ── Infrastructure base implementations ───────────────────────────────────
    exports com.example.onion.infrastructure.common;

    // Open infrastructure base classes so Spring can inspect the class
    // hierarchy of subclasses that live in dependent modules at runtime.
    // (qualified opens: visible only to the listed Spring modules)
    opens com.example.onion.infrastructure.common
        to spring.core, spring.beans, spring.context;
}