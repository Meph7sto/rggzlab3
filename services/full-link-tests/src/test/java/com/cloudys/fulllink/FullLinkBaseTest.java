package com.cloudys.fulllink;

import java.util.Map;
import java.util.UUID;

import com.cloudys.auth.service.RegistrationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for full-link integration tests.
 * Provides a shared PostgreSQL Testcontainers instance and common test utilities.
 *
 * Starts all service modules in a single Spring context with real PostgreSQL.
 */
@SpringBootTest(
    classes = FullLinkBaseTest.FullLinkTestConfig.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
public abstract class FullLinkBaseTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("cloudys_test")
            .withUsername("cloudys_test")
            .withPassword("cloudys_test");

    @LocalServerPort
    protected int port;

    protected final TestRestTemplate restTemplate = new TestRestTemplate();

    @Autowired
    protected RegistrationService registrationService;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    protected String baseUrl() {
        return "http://localhost:" + port;
    }

    protected String authUrl(String path) {
        return baseUrl() + "/api/v2/auth" + path;
    }

    protected String permissionUrl(String path) {
        return baseUrl() + "/api/v2/permission" + path;
    }

    protected String manageUrl(String path) {
        return baseUrl() + "/api/v2/manage" + path;
    }

    protected String productUrl(String path) {
        return baseUrl() + "/api/v2/product" + path;
    }

    protected String requirementsUrl(String path) {
        return baseUrl() + "/api/v2/requirements" + path;
    }

    protected static String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    protected Map<String, Object> registerApprovedUser(String username, String password,
                                                       String displayName, String role) {
        Map<String, Object> body = Map.of(
                "username", username,
                "password", password,
                "display_name", displayName
        );
        ResponseEntity<Map> response = restTemplate.postForEntity(authUrl("/register"), body, Map.class);
        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Failed to register full-link user " + username);
        }
        String userId = String.valueOf(response.getBody().get("user_id"));
        registrationService.approveRegistration(userId, role, null, "full-link-test");
        return response.getBody();
    }

    /**
     * Combined Spring Boot configuration that scans all service packages
     * plus common modules for JPA entities and shared beans.
     */
    @Configuration
    @ComponentScan(basePackages = {
        // Common modules
        "com.cloudys.common.core",
        "com.cloudys.common.dto",
        "com.cloudys.common.security",
        // Business services
        "com.cloudys.auth",
        "com.cloudys.project",
        "com.cloudys.requirement"
    })
    public static class FullLinkTestConfig {
    }
}
