package vn.rms.api.identity;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.Duration;
import java.util.Map;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.core.identity.LoginResult;
import vn.rms.core.identity.SessionView;
import vn.rms.core.identity.UserAuthRecord;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String COOKIE_NAME = "recruitment_session";
    private static final String HOST_COOKIE_NAME = "__Host-recruitment_session";

    private final IdentityAuthenticationService authenticationService;
    private final IdentityRegistrationService registrationService;
    private final AuthTokenWorkflowService tokenWorkflowService;
    private final boolean production;

    public AuthController(
            IdentityAuthenticationService authenticationService,
            IdentityRegistrationService registrationService,
            AuthTokenWorkflowService tokenWorkflowService,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment) {
        this.authenticationService = authenticationService;
        this.registrationService = registrationService;
        this.tokenWorkflowService = tokenWorkflowService;
        this.production = "production".equalsIgnoreCase(environment);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiEnvelope<?>> register(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest servletRequest) {
        IdentityRegistrationService.RegistrationOutcome outcome =
                registrationService.register(request, servletRequest.getRemoteAddr());
        if (outcome.duplicate()) {
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(new ApiEnvelope<>(Map.of("message", "Registration accepted")));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiEnvelope<>(outcome.response()));
    }

    @PostMapping("/login")
    public ApiEnvelope<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        LoginResult result = authenticationService.login(
                request.email(), request.password(), servletRequest.getRemoteAddr());
        UserAuthRecord user = result.user();
        boolean secure = servletRequest.isSecure() || production;
        String cookieName = secure ? HOST_COOKIE_NAME : COOKIE_NAME;
        ResponseCookie cookie = ResponseCookie.from(cookieName, result.sessionToken())
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMillis(vn.rms.core.identity.SessionTokenRules.ABSOLUTE_TTL_MILLIS))
                .build();
        servletResponse.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return new ApiEnvelope<>(new LoginResponse(
                user.id().toString(), user.email(), user.fullName(), user.roles(), user.status()));
    }

    @GetMapping("/session")
    public ApiEnvelope<SessionView> session(HttpServletRequest request) {
        return new ApiEnvelope<>(authenticationService.getSession(extractSessionToken(request)));
    }

    @PostMapping("/verify-email")
    public ApiEnvelope<Map<String, String>> verifyEmail(@Valid @RequestBody TokenRequest request) {
        tokenWorkflowService.verifyEmail(request.token());
        return new ApiEnvelope<>(Map.of("message", "Email verified successfully"));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiEnvelope<Map<String, String>>> resendVerification(
            @Valid @RequestBody EmailRequest request, HttpServletRequest servletRequest) {
        tokenWorkflowService.resendVerification(request.email(), servletRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new ApiEnvelope<>(Map.of("message", "Verification email resent if account exists")));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiEnvelope<Map<String, String>>> forgotPassword(
            @Valid @RequestBody EmailRequest request, HttpServletRequest servletRequest) {
        tokenWorkflowService.forgotPassword(request.email(), servletRequest.getRemoteAddr());
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new ApiEnvelope<>(Map.of("message", "Password reset link sent if account exists")));
    }

    @PostMapping("/reset-password")
    public ApiEnvelope<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        tokenWorkflowService.resetPassword(request.token(), request.newPassword());
        return new ApiEnvelope<>(Map.of("message", "Password reset successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        authenticationService.logout(extractSessionToken(request));
        boolean secure = request.isSecure() || production;
        String cookieName = secure ? HOST_COOKIE_NAME : COOKIE_NAME;
        ResponseCookie cookie = ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(secure)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return ResponseEntity.noContent().build();
    }

    private String extractSessionToken(HttpServletRequest request) {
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
}
