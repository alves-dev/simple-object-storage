package com.alves_dev.sos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.StringUtils;

@Configuration
@ConditionalOnProperty(prefix = "admin-ui", name = "enabled", havingValue = "true")
public class AdminUiSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain adminUiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/admin", "/admin/**")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/login").permitAll()
                        .anyRequest().hasRole("ADMIN_UI"))
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .defaultSuccessUrl("/admin", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"));
        return http.build();
    }

    @Bean
    public PasswordEncoder adminUiPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService adminUiUserDetailsService(
            PasswordEncoder adminUiPasswordEncoder,
            @Value("${admin-ui.username:}") String username,
            @Value("${admin-ui.password:}") String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalStateException(
                    "ADMIN_UI_USERNAME and ADMIN_UI_PASSWORD must be set when ADMIN_UI_ENABLED=true");
        }
        var operator = User.withUsername(username)
                .password(adminUiPasswordEncoder.encode(password))
                .roles("ADMIN_UI")
                .build();
        return new InMemoryUserDetailsManager(operator);
    }
}
