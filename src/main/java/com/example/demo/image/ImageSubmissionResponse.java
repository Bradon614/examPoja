package com.example.demo.image;

import com.example.demo.PojaGenerated;
import java.time.Instant;
import java.util.UUID;

@PojaGenerated
public record ImageSubmissionResponse(
    UUID id, String filename, String email, Instant createdAt) {

  public static ImageSubmissionResponse from(ImageSubmission submission) {
    return new ImageSubmissionResponse(
        submission.getId(),
        submission.getFilename(),
        submission.getEmail(),
        submission.getCreatedAt());
  }
}
