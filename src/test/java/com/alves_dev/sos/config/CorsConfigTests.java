package com.alves_dev.sos.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTests {

    @Test
    void allowsConfiguredOriginsForContentRoutesOnly() {
        CorsConfigurationSource source = new SecurityConfig(null)
                .corsConfigurationSource(new CorsConfig(List.of("https://farm-automation.alves-dev.com")));

        MockHttpServletRequest fileRequest = new MockHttpServletRequest(HttpMethod.GET.name(),
                "/files/ha-automation-fazenda/status.json");
        CorsConfiguration fileConfiguration = source.getCorsConfiguration(fileRequest);

        assertThat(fileConfiguration).isNotNull();
        assertThat(fileConfiguration.checkOrigin("https://farm-automation.alves-dev.com"))
                .isEqualTo("https://farm-automation.alves-dev.com");
        assertThat(fileConfiguration.checkOrigin("https://untrusted.example.com")).isNull();
        assertThat(fileConfiguration.getAllowedMethods()).containsExactly("GET", "HEAD", "OPTIONS");

        MockHttpServletRequest apiRequest = new MockHttpServletRequest(HttpMethod.GET.name(), "/api/v2/files");
        assertThat(source.getCorsConfiguration(apiRequest)).isNull();
    }
}
