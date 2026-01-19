package mk.dmt.msg.controller;

import mk.dmt.msg.dto.AuthResponse;
import mk.dmt.msg.entity.User;
import mk.dmt.msg.security.GoogleTokenVerifier;
import mk.dmt.msg.security.JwtTokenProvider;
import mk.dmt.msg.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final GoogleTokenVerifier googleTokenVerifier;

    @Value("${spring.security.oauth2.client.registration.google.client-id:}")
    private String googleClientId;

    @Value("${app.dev-mode:false}")
    private boolean devMode;

    public AuthController(UserService userService,
                         JwtTokenProvider jwtTokenProvider,
                         GoogleTokenVerifier googleTokenVerifier) {
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.googleTokenVerifier = googleTokenVerifier;
    }

    /**
     * Production endpoint for Google OAuth authentication.
     * Requires a valid Google ID token obtained from Google OAuth flow.
     *
     * Client-side flow:
     * 1. User clicks "Login with Google" on frontend
     * 2. Frontend uses Google Sign-In library to authenticate
     * 3. Google returns an ID token after successful authentication
     * 4. Frontend sends the ID token to this endpoint
     * 5. Backend verifies token with Google servers
     * 6. Backend creates/updates user and returns JWT
     *
     * Request body: { "idToken": "google-id-token-string" }
     */
    @PostMapping("/google")
    public ResponseEntity<?> authenticateWithGoogle(@RequestBody Map<String, String> request) {
        try {
            String idToken = request.get("idToken");

            if (idToken == null || idToken.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Missing idToken in request body"));
            }

            // Verify the token with Google servers
            // This ensures the user actually authenticated with Google
            GoogleTokenVerifier.GoogleUserInfo userInfo =
                    new GoogleTokenVerifier.GoogleUserInfo(googleTokenVerifier.verifyToken(idToken));

            // Verify email is verified by Google
            if (!userInfo.isEmailVerified()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Email not verified by Google"));
            }

            // Create or update user in our database
            User user = userService.createOrUpdateUser(
                    userInfo.getGoogleId(),
                    userInfo.getEmail(),
                    userInfo.getName(),
                    userInfo.getPictureUrl()
            );

            // Generate our JWT token
            String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId());

            AuthResponse response = new AuthResponse(token, user.getEmail(), user.getName());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid Google token: " + e.getMessage()));
        }
    }

    /**
     * DEVELOPMENT/TESTING ONLY endpoint for simulating Google OAuth login.
     * This bypasses Google verification - ONLY enabled when app.dev-mode=true
     *
     * WARNING: Never use this in production! It allows anyone to impersonate any Google user.
     *
     * Request body:
     * {
     *   "googleId": "google-user-id",
     *   "email": "user@example.com",
     *   "name": "John Doe",
     *   "pictureUrl": "https://example.com/picture.jpg"
     * }
     */
    @PostMapping("/google/dev")
    public ResponseEntity<?> authenticateWithGoogleDev(@RequestBody Map<String, String> request) {
        if (!devMode) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Development endpoint disabled. Use /api/auth/google with a valid Google ID token."));
        }

        String googleId = request.get("googleId");
        String email = request.get("email");
        String name = request.get("name");
        String pictureUrl = request.get("pictureUrl");

        // Create or update user (NO VERIFICATION - testing only!)
        User user = userService.createOrUpdateUser(googleId, email, name, pictureUrl);

        // Generate JWT token
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId());

        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getName());
        return ResponseEntity.ok(response);
    }

    /**
     * This endpoint would be automatically called by Spring Security OAuth2 after successful Google login.
     * It's provided here as a reference for production implementation.
     */
    @GetMapping("/login/oauth2/code/google")
    public ResponseEntity<AuthResponse> handleGoogleCallback(OAuth2AuthenticationToken authentication) {
        OAuth2User oAuth2User = authentication.getPrincipal();

        String googleId = oAuth2User.getAttribute("sub");
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String pictureUrl = oAuth2User.getAttribute("picture");

        User user = userService.createOrUpdateUser(googleId, email, name, pictureUrl);
        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getId());

        AuthResponse response = new AuthResponse(token, user.getEmail(), user.getName());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getAuthConfig() {
        return ResponseEntity.ok(Map.of(
                "googleClientId", googleClientId,
                "message", "Use this client ID for Google OAuth authentication"
        ));
    }
}
