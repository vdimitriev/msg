package mk.dmt.msg.config;

import com.google.api.gax.core.CredentialsProvider;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.pubsub.v1.Publisher;
import com.google.pubsub.v1.TopicName;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.io.IOException;

@Configuration
public class PubSubConfig {

    @Value("${google.cloud.project-id}")
    private String projectId;

    @Value("${google.cloud.credentials.location}")
    private String credentialsLocation;

    @Value("${google.cloud.pubsub.topic-id}")
    private String topicId;

    @Bean
    public Publisher publisher() throws IOException {
        Resource resource = new ClassPathResource(credentialsLocation.replace("classpath:", ""));
        GoogleCredentials credentials = GoogleCredentials.fromStream(resource.getInputStream());
        CredentialsProvider credentialsProvider = FixedCredentialsProvider.create(credentials);

        TopicName topicName = TopicName.of(projectId, topicId);

        return Publisher.newBuilder(topicName)
                .setCredentialsProvider(credentialsProvider)
                .build();
    }
}
