package dev.sift.ingestion.config;

import java.net.URI;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

/** Beans for object storage, the embedding model, and ingestion infrastructure. */
@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class IngestionConfig {
    @Bean
    S3Client s3Client(StorageProperties storage) {
        var credentials = AwsBasicCredentials.create(storage.accessKey(), storage.secretKey());
        var serviceConfig = S3Configuration.builder()
                .pathStyleAccessEnabled(storage.pathStyleAccess())
                .build();
        return S3Client.builder()
                .endpointOverride(URI.create(storage.endpoint()))
                .region(Region.of(storage.region()))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .serviceConfiguration(serviceConfig)
                .build();
    }
}
