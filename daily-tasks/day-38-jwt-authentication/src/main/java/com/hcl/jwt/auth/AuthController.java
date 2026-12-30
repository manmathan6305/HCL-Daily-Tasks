package com.hcl.jwt.auth;

import com.hcl.jwt.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record LogoutRequest(String refreshToken) {}
    public record TokenResponse(String accessToken, String refreshToken, String tokenType, long expiresInSeconds) {}

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            AppUserRepository userRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
        AppUserEntity user = userRepository.findByUsernameIgnoreCase(request.username().trim())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        return ResponseEntity.ok(new TokenResponse(
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                "Bearer",
                jwtService.getAccessExpirationSeconds()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            Claims claims = jwtService.parseAndValidate(request.refreshToken(), JwtService.TYPE_REFRESH);
            AppUserEntity user = userRepository.findByUsernameIgnoreCase(claims.getSubject())
                    .orElseThrow(() -> new BadCredentialsException("User not found"));
            // Rotate refresh token: revoke old refresh jti before issuing new pair
            jwtService.revokeToken(request.refreshToken());
            return ResponseEntity.ok(new TokenResponse(
                    jwtService.generateAccessToken(user),
                    jwtService.generateRefreshToken(user),
                    "Bearer",
                    jwtService.getAccessExpirationSeconds()
            ));
        } catch (JwtException ex) {
            throw new BadCredentialsException("Invalid, expired, or revoked refresh token.", ex);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            HttpServletRequest httpRequest,
            @RequestBody(required = false) LogoutRequest body) {
        String authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwtService.revokeToken(authHeader.substring(7).trim());
        }
        if (body != null && body.refreshToken() != null && !body.refreshToken().isBlank()) {
            jwtService.revokeToken(body.refreshToken().trim());
        }
        return ResponseEntity.noContent().build();
    }
}
