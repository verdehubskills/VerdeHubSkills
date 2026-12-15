package com.verdehubskills.api.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SecurityConfigTest {

    @Test
    void corsAllowsOnlyExplicitOrigins() {
        var config = new SecurityConfig(null, "https://app.example, https://admin.example", false);
        var cors = config.corsConfigurationSource().getCorsConfiguration(
                new org.springframework.mock.web.MockHttpServletRequest("GET", "/api/vagas"));

        assertEquals(java.util.List.of("https://app.example", "https://admin.example"),
                cors.getAllowedOrigins());
    }

    @Test
    void corsRejectsWildcardOrigin() {
        assertThrows(IllegalStateException.class, () -> new SecurityConfig(null, "*", false));
    }
}
