package com.example.demo.endpoint.controller;

import com.example.demo.PojaGenerated;
import java.util.Map;
import java.util.UUID;

import com.example.demo.handler.ImageNotFoundException;
import com.example.demo.image.ImageSubmissionResponse;
import com.example.demo.service.ImageEmailService;
import com.example.demo.service.ImageSubmissionService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@PojaGenerated
@RestController
@RequestMapping("/api/images")
@AllArgsConstructor
public class ImageController {

  private final ImageSubmissionService submissionService;
  private final ImageEmailService emailService;

  @PostMapping
  public ResponseEntity<ImageSubmissionResponse> submitImage(
      @RequestParam("file") MultipartFile file, @RequestParam("email") String email) {
    var response = submissionService.submit(file, email);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Map<String, String>> requestBlackAndWhiteEmail(@PathVariable UUID id) {
    submissionService.getById(id);
    emailService.sendBlackAndWhiteDownloadLink(id);
    return ResponseEntity.accepted()
        .body(Map.of("message", "L'envoi de l'email a été lancé de manière asynchrone"));
  }

  @ExceptionHandler(ImageNotFoundException.class)
  public ResponseEntity<Map<String, String>> handleNotFound(ImageNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
  }
}
