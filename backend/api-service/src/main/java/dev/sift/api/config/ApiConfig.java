package dev.sift.api.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import java.net.URI;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class ApiConfig {
    @Bean
    S3Client s3Client(StorageProperties storage) {
        var credentials = AwsBasicCredentials.create(
                storage.accessKey(), storage.secretKey());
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