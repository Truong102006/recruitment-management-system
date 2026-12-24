package vn.rms.api.config;

import java.util.Arrays;
import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.CorsFilter;
import vn.rms.api.identity.IdentityAuthenticationService;
import vn.rms.api.identity.SessionAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class ApiSecurityConfiguration {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    UserDetailsService noBuiltInUsers() {
        return username -> {
            throw new UsernameNotFoundException("Use the RMS session authentication flow");
        };
    }

    @Bean
    SecurityFilterChain apiFilterChain(
            HttpSecurity http,
            IdentityAuthenticationService authenticationService,
            ObjectMapper objectMapper,
            @Value("${rms.web-origin:http://127.0.0.1:5173}") String webOrigin,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment) throws Exception {
        SessionAuthenticationFilter sessionFilter =
                new SessionAuthenticationFilter(authenticationService, objectMapper, webOrigin, environment);
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health", "/api/skills").permitAll()
                        .anyRequest().permitAll())
                .addFilterBefore(sessionFilter, CorsFilter.class)
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${rms.web-origin:http://127.0.0.1:5173}") String webOrigin) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
                webOrigin, "http://127.0.0.1:5173", "http://localhost:5173"));
        configuration.setAllowCredentials(true);
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList(
                "Content-Type", "Authorization", "X-CSRF-Token", "X-Trace-Id", "Idempotency-Key"));
        configuration.setExposedHeaders(Arrays.asList("X-Trace-Id", "Set-Cookie"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
