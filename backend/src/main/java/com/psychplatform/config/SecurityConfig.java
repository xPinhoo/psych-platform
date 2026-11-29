package com.psychplatform.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.psychplatform.auth.JwtProperties;

@Configuration
@EnableMethodSecurity // enables @PreAuthorize on controller/service methods
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    /**
     * Spring MVC's exception-handling machinery. Security errors happen in filters, BEFORE a
     * request reaches any controller, so @RestControllerAdvice never sees them on its own.
     * Handing them to this resolver routes them to GlobalExceptionHandler, giving 401/403 the
     * same problem+json format as every other error.
     */
    private final HandlerExceptionResolver exceptionResolver;

    SecurityConfig(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.exceptionResolver = exceptionResolver;
    }

    /** The rules every HTTP request goes through, in order. First match wins. */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint unauthorized =
                (request, response, ex) -> exceptionResolver.resolveException(request, response, null, ex);
        AccessDeniedHandler forbidden =
                (request, response, ex) -> exceptionResolver.resolveException(request, response, null, ex);

        http
                // 401 = "who are you?" (no/invalid token). 403 = "I know you, but you can't do this".
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(unauthorized)
                        .accessDeniedHandler(forbidden))
                // CSRF protects cookie-based sessions. We use Bearer tokens in a header, which a
                // malicious site can't make the browser send automatically, so CSRF doesn't apply.
                .csrf(AbstractHttpConfigurer::disable)
                // No HttpSession: every request must carry its own token.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/psychologists/**").permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        // Role areas are ALSO checked here, before the request reaches Spring MVC.
                        // @PreAuthorize alone runs after @Valid, so a non-admin posting a bad body
                        // would get a 400 listing the admin API's fields instead of a 403.
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/psychologist/**").hasRole("PSYCHOLOGIST")
                        .anyRequest().authenticated())
                // Validate "Authorization: Bearer <jwt>" on every request using the JwtDecoder below.
                // A present-but-bad token (expired, tampered) also goes through our 401 handler.
                .oauth2ResourceServer(o -> o
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(unauthorized));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties props) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey(props)));
    }

    @Bean
    JwtDecoder jwtDecoder(JwtProperties props) {
        return NimbusJwtDecoder.withSecretKey(secretKey(props))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Turns the token's "role" claim (e.g. "PSYCHOLOGIST") into the Spring authority
     * "ROLE_PSYCHOLOGIST", so hasRole('PSYCHOLOGIST') works in security rules.
     */
    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        var authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;
    }

    private static SecretKey secretKey(JwtProperties props) {
        return new SecretKeySpec(props.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
