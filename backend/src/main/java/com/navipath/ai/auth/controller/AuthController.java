package com.navipath.ai.auth.controller;

import com.navipath.ai.auth.dto.*;
import com.navipath.ai.auth.service.AuthService;
import com.navipath.ai.common.api.ApiResponse;
import com.navipath.ai.common.api.RequestIdFilter;
import com.navipath.ai.common.exception.UnauthorizedException;
import com.navipath.ai.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public static final String REFRESH_COOKIE_NAME = "NAVIPATH_REFRESH";
    private final AuthService authService;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @Value("${jwt.refresh-ttl:P7D}")
    private String refreshTtlStr = "P7D";

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/csrf")
    public ResponseEntity<ApiResponse<CsrfResponse>> getCsrfToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        String tokenVal = csrfToken != null ? csrfToken.getToken() : "";
        if (!tokenVal.isBlank()) {
            response.setHeader("X-XSRF-TOKEN", tokenVal);
        }
        CsrfResponse csrfResponse = new CsrfResponse(tokenVal);
        return ResponseEntity.ok(ApiResponse.ok(csrfResponse, RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest req,
            HttpServletResponse response) {
        AuthService.AuthResult result = authService.register(req);
        setRefreshCookie(response, result.getRawRefreshToken(), Duration.parse(refreshTtlStr));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(result.getAuthResponse(), "Account registered successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest req,
            HttpServletResponse response) {
        AuthService.AuthResult result = authService.login(req);
        setRefreshCookie(response, result.getRawRefreshToken(), Duration.parse(refreshTtlStr));
        return ResponseEntity.ok(ApiResponse.ok(result.getAuthResponse(), "Login successful", RequestIdFilter.getCurrentRequestId()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String rawCookieToken,
            HttpServletResponse response) {
        try {
            AuthService.AuthResult result = authService.refresh(rawCookieToken);
            setRefreshCookie(response, result.getRawRefreshToken(), Duration.parse(refreshTtlStr));
            return ResponseEntity.ok(ApiResponse.ok(result.getAuthResponse(), "Token refreshed successfully", RequestIdFilter.getCurrentRequestId()));
        } catch (UnauthorizedException ex) {
            clearRefreshCookie(response);
            throw ex;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String rawCookieToken,
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletResponse response) {
        Long userId = principal != null ? principal.getId() : null;
        authService.logout(rawCookieToken, userId);
        clearRefreshCookie(response);
        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully", RequestIdFilter.getCurrentRequestId()));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required.");
        }
        UserDto userDto = authService.getCurrentUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(userDto, RequestIdFilter.getCurrentRequestId()));
    }

    private void setRefreshCookie(HttpServletResponse response, String token, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, token)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/api/v1/auth")
                .sameSite("Lax")
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/api/v1/auth")
                .sameSite("Lax")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
