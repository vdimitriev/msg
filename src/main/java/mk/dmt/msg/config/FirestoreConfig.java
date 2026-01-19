package mk.dmt.msg.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;

@Configuration
public class FirestoreConfig {

    @Value("${google.cloud.project-id}")
    private String projectId;

    @Value("${google.cloud.firestore.database-id:(default)}")
    private String databaseId;

    @Value("${google.cloud.credentials.location}")
    private String credentialsLocation;

    @Bean
    public Firestore firestore() throws IOException {
        Resource resource = new ClassPathResource(credentialsLocation.replace("classpath:", ""));
        GoogleCredentials credentials = GoogleCredentials.fromStream(resource.getInputStream());

        FirestoreOptions options = FirestoreOptions.newBuilder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .setDatabaseId(databaseId)
                .build();

        return options.getService();
    }
}
