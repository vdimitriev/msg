package mk.dmt.msg.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;

/**
 * Service for verifying Google OAuth ID tokens.
 * This ensures that only actual Google users can authenticate.
 */
@Component
public class GoogleTokenVerifier {

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String googleClientId;

    /**
     * Verifies a Google ID token and extracts the user information.
     * This validates that the token was actually issued by Google for our application.
     *
     * @param idTokenString The ID token string from Google OAuth
     * @return GoogleIdToken.Payload containing verified user information
     * @throws GeneralSecurityException if token verification fails
     * @throws IOException if there's a network error
     */
    public Payload verifyToken(String idTokenString) throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                new GsonFactory())
                .setAudience(Collections.singletonList(googleClientId))
                .build();

        GoogleIdToken idToken = verifier.verify(idTokenString);

        if (idToken == null) {
            throw new GeneralSecurityException("Invalid ID token");
        }

        return idToken.getPayload();
    }

    /**
     * Extracts user information from the verified payload.
     */
    public static class GoogleUserInfo {
        private final String googleId;
        private final String email;
        private final String name;
        private final String pictureUrl;
        private final boolean emailVerified;

        public GoogleUserInfo(Payload payload) {
            this.googleId = payload.getSubject();
            this.email = payload.getEmail();
            this.name = (String) payload.get("name");
            this.pictureUrl = (String) payload.get("picture");
            this.emailVerified = payload.getEmailVerified();
        }

        public String getGoogleId() {
            return googleId;
        }

        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public boolean isEmailVerified() {
            return emailVerified;
        }
    }
}
