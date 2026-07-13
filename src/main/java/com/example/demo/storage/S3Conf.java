package com.example.demo.storage;

import com.example.demo.PojaGenerated;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@PojaGenerated
@Configuration
public class S3Conf {

  @Getter private final String bucket;
  private final Region region;

  public S3Conf(
      @Value("${aws.s3.bucket}") String bucket, @Value("${aws.region}") Region region) {
    this.bucket = bucket;
    this.region = region;
  }

  @Bean
  public S3Client s3Client() {
    return S3Client.builder().region(region).build();
  }

  @Bean
  public S3Presigner s3Presigner() {
    return S3Presigner.builder().region(region).build();
  }
}
