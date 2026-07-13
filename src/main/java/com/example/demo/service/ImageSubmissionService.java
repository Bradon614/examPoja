package com.example.demo.service;

import com.example.demo.PojaGenerated;
import com.example.demo.handler.ImageNotFoundException;
import com.example.demo.handler.ImageProcessingException;
import com.example.demo.image.ImageSubmission;
import com.example.demo.repository.ImageSubmissionRepository;
import com.example.demo.image.ImageSubmissionResponse;
import com.example.demo.storage.S3StorageService;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@PojaGenerated
@Service
@AllArgsConstructor
public class ImageSubmissionService {

  private static final Set<String> ALLOWED_CONTENT_TYPES =
      Set.of("image/jpeg", "image/jpg", "image/png");

  private final ImageSubmissionRepository repository;
  private final S3StorageService s3StorageService;

  @Transactional
  public ImageSubmissionResponse submit(MultipartFile file, String email) {
    validateFile(file);
    validateEmail(email);

    var id = UUID.randomUUID();
    var filename = file.getOriginalFilename();
    if (filename == null || filename.isBlank()) {
      filename = id + ".bin";
    }

    var s3Key = "original/" + id + "/" + filename;

    try {
      s3StorageService.upload(s3Key, file.getBytes(), file.getContentType());
    } catch (Exception e) {
      throw new ImageProcessingException("Impossible d'enregistrer l'image sur S3", e);
    }

    var submission =
        ImageSubmission.builder()
            .id(id)
            .filename(filename)
            .email(email.trim())
            .createdAt(Instant.now())
            .s3OriginalKey(s3Key)
            .build();

    repository.save(submission);
    return ImageSubmissionResponse.from(submission);
  }

  public ImageSubmission getById(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new ImageNotFoundException("Soumission introuvable: " + id));
  }

  private void validateFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("Le fichier image est obligatoire");
    }

    var contentType = file.getContentType();
    if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
      throw new IllegalArgumentException("Seuls les formats JPG et PNG sont acceptés");
    }
  }

  private void validateEmail(String email) {
    if (email == null || email.isBlank() || !email.contains("@")) {
      throw new IllegalArgumentException("Email invalide");
    }
  }
}
