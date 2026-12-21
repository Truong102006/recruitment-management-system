package vn.rms.api.identity;

import tools.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.rms.api.common.ApiError;
import vn.rms.core.identity.SessionAuthContext;

public class SessionAuthenticationFilter extends OncePerRequestFilter {
    public static final String SESSION_CONTEXT_ATTRIBUTE = SessionAuthenticationFilter.class.getName() + ".context";
    private static final String COOKIE_NAME = "recruitment_session";
    private static final String HOST_COOKIE_NAME = "__Host-recruitment_session";
    private static final List<String> PUBLIC_MUTATION_PATHS = List.of(
            "/api/auth/register", "/api/auth/login", "/api/auth/verify-email",
            "/api/auth/resend-verification", "/api/auth/forgot-password", "/api/auth/reset-password");

    private final IdentityAuthenticationService authenticationService;
    private final ObjectMapper objectMapper;
    private final List<String> allowedOrigins;
    private final boolean production;

    public SessionAuthenticationFilter(
            IdentityAuthenticationService authenticationService,
            ObjectMapper objectMapper,
            @Value("${rms.web-origin:http://127.0.0.1:5173}") String webOrigin,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment) {
        this.authenticationService = authenticationService;
        this.objectMapper = objectMapper;
        this.production = "production".equalsIgnoreCase(environment);
        this.allowedOrigins = production
                ? List.of(webOrigin)
                : Arrays.asList(webOrigin, "http://localhost:5173", "http://127.0.0.1:5173",
                        "http://localhost:3000", "http://127.0.0.1:3000");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String method = request.getMethod().toUpperCase(java.util.Locale.ROOT);
        boolean mutation = !HttpMethod.GET.matches(method)
                && !HttpMethod.HEAD.matches(method)
                && !HttpMethod.OPTIONS.matches(method);
        if (mutation && !originAllowed(request.getHeader("Origin"))) {
            writeError(response, request, HttpServletResponse.SC_FORBIDDEN,
                    "FORBIDDEN", request.getHeader("Origin") == null
                            ? "Missing required Origin header" : "Origin is not permitted");
            return;
        }

        String rawToken = extractToken(request);
        SessionAuthContext session = rawToken == null ? null
                : authenticationService.validateSessionToken(rawToken).orElse(null);
        if (session != null) {
            request.setAttribute(SESSION_CONTEXT_ATTRIBUTE, session);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            session.session().userId().toString(), null,
                            session.session().roles().stream()
                                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                                    .toList());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        boolean protectedAuthRoute = request.getRequestURI().equals("/api/auth/session")
                || request.getRequestURI().equals("/api/auth/logout");
        if (protectedAuthRoute && session == null) {
            writeError(response, request, HttpServletResponse.SC_UNAUTHORIZED,
                    "UNAUTHORIZED", "Session cookie required");
            return;
        }

        if (mutation && session != null) {
            String providedToken = request.getHeader("X-CSRF-Token");
            if (!authenticationService.isCsrfTokenValid(providedToken, session)) {
                writeError(response, request, HttpServletResponse.SC_FORBIDDEN,
                        "FORBIDDEN", providedToken == null
                                ? "Missing X-CSRF-Token header" : "Invalid CSRF token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean originAllowed(String origin) {
        if (origin == null || origin.isBlank()) {
            return !production;
        }
        return allowedOrigins.contains(origin);
    }

    private String extractToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (String candidate : List.of(HOST_COOKIE_NAME, COOKIE_NAME)) {
                for (Cookie cookie : cookies) {
                    if (candidate.equals(cookie.getName()) && !cookie.getValue().isBlank()) {
                        return cookie.getValue();
                    }
                }
            }
        }
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7).trim();
            return token.isEmpty() ? null : token;
        }
        return null;
    }

    private void writeError(
            HttpServletResponse response, HttpServletRequest request, int status, String code, String message)
            throws IOException {
        String traceId = request.getHeader("X-Trace-Id");
        try {
            traceId = traceId == null ? UUID.randomUUID().toString() : UUID.fromString(traceId).toString();
        } catch (IllegalArgumentException invalidTraceId) {
            traceId = UUID.randomUUID().toString();
        }
        response.setStatus(status);
        response.setContentType("application/json");
        response.setHeader("X-Trace-Id", traceId);
        objectMapper.writeValue(response.getOutputStream(), new ApiError(code, message, traceId, null));
    }
}
