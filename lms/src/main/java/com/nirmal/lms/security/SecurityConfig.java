package com.nirmal.lms.security;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
public class SecurityConfig {

    @Bean
    SecretKey jwtKey(@Value("${app.jwt.secret}") String secret) {
        return new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtKey));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtKey) {
        return NimbusJwtDecoder.withSecretKey(jwtKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        DefaultBearerTokenResolver headerTokenResolver = new DefaultBearerTokenResolver();
        BearerTokenResolver cookieTokenResolver = request -> {
            String headerToken = headerTokenResolver.resolve(request);
            if (headerToken != null) return headerToken;
            if (request.getCookies() == null) return null;
            for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                if ("LMS_TOKEN".equals(cookie.getName())) return cookie.getValue();
            }
            return null;
        };

        http.csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/login", "/api/auth/login", "/css/**", "/error").permitAll()
                    .requestMatchers(HttpMethod.GET, "/member/new").permitAll()
                    .requestMatchers(HttpMethod.POST, "/members").permitAll()
                    .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth
                    .bearerTokenResolver(cookieTokenResolver)
                    .jwt(Customizer.withDefaults())
                    .authenticationEntryPoint((request, response, exception) -> {
                        if (request.getRequestURI().contains("/api/")) {
                            response.sendError(401, "Unauthorized");
                        } else {
                            response.sendRedirect(request.getContextPath() + "/login");
                        }
                    }));

        return http.build();
    }
}
