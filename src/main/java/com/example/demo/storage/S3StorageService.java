package com.example.demo.storage;

import com.example.demo.PojaGenerated;
import java.io.IOException;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@PojaGenerated
@Service
@RequiredArgsConstructor
public class S3StorageService {

  private final S3Client s3Client;
  private final S3Presigner s3Presigner;
  private final S3Conf s3Conf;

  @Value("${app.s3.presigned-url-duration-hours:24}")
  private long presignedUrlDurationHours;

  public void upload(String key, byte[] content, String contentType) {
    s3Client.putObject(
        PutObjectRequest.builder()
            .bucket(s3Conf.getBucket())
            .key(key)
            .contentType(contentType)
            .build(),
        RequestBody.fromBytes(content));
  }

  public byte[] download(String key) throws IOException {
    try (var response =
        s3Client.getObject(
            GetObjectRequest.builder().bucket(s3Conf.getBucket()).key(key).build())) {
      return response.readAllBytes();
    }
  }

  public String generatePresignedUrl(String key) {
    var presignRequest =
        GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofHours(presignedUrlDurationHours))
            .getObjectRequest(
                GetObjectRequest.builder().bucket(s3Conf.getBucket()).key(key).build())
            .build();
    return s3Presigner.presignGetObject(presignRequest).url().toString();
  }
}
