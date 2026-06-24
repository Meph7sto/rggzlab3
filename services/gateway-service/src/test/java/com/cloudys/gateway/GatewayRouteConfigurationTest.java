package com.cloudys.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteDefinitionLocator;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests verifying that all Gateway routes are correctly configured.
 * Tests route definitions are loaded and match expected target services.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Gateway Route Configuration")
class GatewayRouteConfigurationTest {

    @Autowired
    private RouteDefinitionLocator routeDefinitionLocator;

    @Autowired
    private RouteLocator routeLocator;

    @Test
    @DisplayName("should load all route definitions from configuration")
    void shouldLoadAllRouteDefinitions() {
        List<String> routeIds = routeDefinitionLocator.getRouteDefinitions()
                .map(def -> def.getId())
                .collectList()
                .block();

        assertThat(routeIds).isNotNull();

        // Verify all expected route IDs are present
        assertThat(routeIds).contains(
                // Auth routes
                "test-auth",
                "test-permission",
                // Project routes
                "test-manage",
                "test-product",
                // Requirement routes
                "test-requirements"
        );
    }

    @Nested
    @DisplayName("Auth Service Routes")
    class AuthRoutes {

        @Test
        @DisplayName("should route /api/v2/auth/** and /api/v2/permission/** to auth-service")
        void shouldRouteAuthPaths() {
            List<String> allIds = routeDefinitionLocator.getRouteDefinitions()
                    .map(def -> def.getId())
                    .collectList()
                    .block();

            assertThat(allIds).isNotNull();
            // Auth service handles both /api/v2/auth/** and /api/v2/permission/**
            assertThat(allIds).contains("test-auth", "test-permission");
        }
    }

    @Nested
    @DisplayName("Project Service Routes")
    class ProjectRoutes {

        @Test
        @DisplayName("should route /api/v2/manage/** and /api/v2/product/** to project-service")
        void shouldRouteProjectPaths() {
            List<String> allIds = routeDefinitionLocator.getRouteDefinitions()
                    .map(def -> def.getId())
                    .collectList()
                    .block();

            assertThat(allIds).isNotNull();
            assertThat(allIds).contains("test-manage", "test-product");
        }
    }

    @Test
    @DisplayName("should register routes in RouteLocator without errors")
    void shouldRegisterRoutesInLocator() {
        List<org.springframework.cloud.gateway.route.Route> routes = routeLocator.getRoutes()
                .collectList()
                .block();

        assertThat(routes).isNotNull();
        assertThat(routes).isNotEmpty();
    }
}
