package com.example.demo.service;

import com.example.demo.PojaGenerated;
import com.example.demo.handler.ImageNotFoundException;
import com.example.demo.handler.ImageProcessingException;
import com.example.demo.repository.ImageSubmissionRepository;
import com.example.demo.mail.Email;
import com.example.demo.mail.Mailer;
import com.example.demo.storage.S3StorageService;
import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@PojaGenerated
@Service
@AllArgsConstructor
@Slf4j
public class ImageEmailService {

  private final ImageSubmissionRepository repository;
  private final S3StorageService s3StorageService;
  private final ImageProcessingService imageProcessingService;
  private final Mailer mailer;

  @Async("imageTaskExecutor")
  @Transactional(readOnly = true)
  public void sendBlackAndWhiteDownloadLink(UUID submissionId) {
    var submission =
        repository
            .findById(submissionId)
            .orElseThrow(
                () -> new ImageNotFoundException("Soumission introuvable: " + submissionId));

    try {
      var originalBytes = s3StorageService.download(submission.getS3OriginalKey());
      var blackAndWhiteBytes = imageProcessingService.toBlackAndWhite(originalBytes);
      var blackAndWhiteKey = "bw/" + submissionId + ".png";

      s3StorageService.upload(
          blackAndWhiteKey,
          blackAndWhiteBytes,
          imageProcessingService.blackAndWhiteContentType());

      var downloadUrl = s3StorageService.generatePresignedUrl(blackAndWhiteKey);
      sendEmail(submission.getEmail(), submission.getFilename(), downloadUrl);
    } catch (Exception e) {
      log.error("Echec envoi email pour la soumission {}", submissionId, e);
      throw new ImageProcessingException("Impossible d'envoyer l'email", e);
    }
  }

  private void sendEmail(String recipient, String filename, String downloadUrl)
      throws AddressException {
    var htmlBody =
        """
        <p>Bonjour,</p>
        <p>Votre image <strong>%s</strong> est disponible en noir et blanc.</p>
        <p><a href="%s">Télécharger l'image</a></p>
        <p>Ce lien expire dans 24 heures.</p>
        """
            .formatted(filename, downloadUrl);

    mailer.accept(
        new Email(
            new InternetAddress(recipient),
            List.of(),
            List.of(),
            "Votre image en noir et blanc",
            htmlBody,
            List.of()));
  }
}
