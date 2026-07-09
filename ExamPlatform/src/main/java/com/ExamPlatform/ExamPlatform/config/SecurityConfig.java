package com.ExamPlatform.ExamPlatform.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Wire in the CORS config below — without this, Security's own
                // filter chain can block preflight requests before they reach your controllers
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Disable CSRF — this is a stateless REST API consumed by Angular,
                // not a server-rendered form app. If you later add cookie-based auth, revisit
                // this.
                .csrf(csrf -> csrf.disable())

                // No server-side sessions — you'll likely issue JWTs later
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/test/**").permitAll() // tighten once JWT auth is added
                        .requestMatchers("/error").permitAll()

                        // Everything else requires authentication
                        .anyRequest().authenticated())

                // Disable default login form / basic auth popups
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // List explicit origins — required because allowCredentials(true) + "*" is
        // rejected by browsers
        config.setAllowedOriginPatterns(List.of(
                "http://localhost:4200",
                "https://*.ngrok-free.dev",
                "https://*.ngrok-free.app"
        // add your deployed frontend origin here too, e.g. "https://yourapp.com"
        ));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization")); // useful once you return JWTs in headers
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // cache preflight response for 1 hour

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}