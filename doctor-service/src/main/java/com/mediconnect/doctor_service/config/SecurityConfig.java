
package com.mediconnect.doctor_service.config;

import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${security.jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecretKey secretKey() {
        byte[] decodedKey = java.util.Base64.getDecoder()
                .decode(jwtSecret);

        return new SecretKeySpec(decodedKey, "HmacSHA256");
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String role = jwt.getClaimAsString("role");

            return role == null
                    ? List.of()
                    : List.of(new SimpleGrantedAuthority("ROLE_" + role));
        });

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Anyone can browse doctors and their availability
                        .requestMatchers(HttpMethod.GET, "/api/doctors/**").permitAll()

                        // Doctors can manage their profiles
                        .requestMatchers(HttpMethod.POST, "/api/doctors").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT, "/api/doctors/**").hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/doctors/**").hasRole("DOCTOR")

                        // Patients can reserve or release availability slots
                        .requestMatchers(HttpMethod.POST, "/api/doctors/*/availability/*/reserve").hasRole("PATIENT")
                        .requestMatchers(HttpMethod.POST, "/api/doctors/*/availability/*/release").hasRole("PATIENT")

                        // Doctors can manage availability slots
                        .requestMatchers("/api/doctors/*/availability/**").hasRole("DOCTOR")

                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()))
                )
                .build();
    }
}
