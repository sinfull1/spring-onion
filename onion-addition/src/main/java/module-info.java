/**
 * Business module: Addition.
 *
 * Depends on onion.common for shared contracts and base implementations.
 * Requires Spring modules for DI, web MVC, and auto-configuration.
 * Lombok is a compile-time-only dependency (requires static).
 *
 * Every package is opened to Spring so that it can:
 *  - proxy @Component beans (spring.core / spring.beans)
 *  - wire @RestController handlers (spring.webmvc)
 *  - run @SpringBootApplication (spring.boot.autoconfigure)
 */
module onion.addition {

    // ── Library dependencies ──────────────────────────────────────────────────
    requires onion.common;

    // ── Spring framework ──────────────────────────────────────────────────────
    requires spring.core;
    requires spring.beans;
    requires spring.context;
    requires spring.web;
    requires spring.webmvc;
    requires spring.boot;
    requires spring.boot.autoconfigure;

    // ── Compile-time only ─────────────────────────────────────────────────────
    requires static lombok;

    // ── Open packages to Spring ───────────────────────────────────────────────
    // Application entry-point package (SpringOnionApplication)
    opens com.example.onion
        to spring.core, spring.beans, spring.context,
           spring.boot, spring.boot.autoconfigure;

    // Domain layer
    opens com.example.onion.domain.module
        to spring.core, spring.beans, spring.context;
    opens com.example.onion.domain.module.ports.outbound
        to spring.core;

    // Application layer
    opens com.example.onion.application.module
        to spring.core, spring.beans, spring.context;
    opens com.example.onion.application.module.ports.outbound
        to spring.core;

    // Infrastructure layer
    opens com.example.onion.infrastructure.module
        to spring.core, spring.beans, spring.context;
    opens com.example.onion.infrastructure.module.controllers
        to spring.core, spring.beans, spring.webmvc;
    opens com.example.onion.infrastructure.module.events
        to spring.core, spring.beans, spring.context;
    opens com.example.onion.infrastructure.module.external
        to spring.core, spring.beans;
    opens com.example.onion.infrastructure.module.repository
        to spring.core, spring.beans, spring.context;
    opens com.example.onion.infrastructure.module.ports.inbound
        to spring.core;
}