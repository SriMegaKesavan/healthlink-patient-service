package com.healthlink.patient_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)   // enables @PreAuthorize on controllers
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Actuator — public (for Kubernetes probes)
                .requestMatchers("/actuator/health/**").permitAll()
                // FHIR ingestion — HOSPITAL or ADMIN role only
                .requestMatchers(HttpMethod.POST, "/api/records/ingest").hasAnyRole("HOSPITAL", "ADMIN")
                // Patient self-service — PATIENT role only
                .requestMatchers("/api/patients/my-records").hasRole("PATIENT")
                // Admin operations
                .requestMatchers("/api/patients/admin/**").hasRole("ADMIN")
                // DOH Analyst — anonymised data only
                .requestMatchers("/api/patients/analytics/**").hasRole("DOH_ANALYST")
                // All other patient endpoints require authentication
                .anyRequest().authenticated()
            )
            // This is what makes it a Resource Server — it validates the JWT
            // from auth-service instead of managing its own sessions/passwords
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter()))
            );

        return http.build();
    }

    /**
     * Extracts roles from the JWT "role" claim.
     * The auth-service puts the role in the JWT — we just read it here.
     * Spring Security expects roles prefixed with "ROLE_" internally.
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthConverter() {
        JwtGrantedAuthoritiesConverter converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName("role");     // matches what auth-service puts in JWT
        converter.setAuthorityPrefix("ROLE_");         // Spring Security convention

        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(converter);
        return jwtConverter;
    }
}
