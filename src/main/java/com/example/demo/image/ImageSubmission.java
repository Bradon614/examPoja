package com.example.demo.image;

import com.example.demo.PojaGenerated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@PojaGenerated
@Entity
@Table(name = "image_submission")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageSubmission {

  @Id private UUID id;

  @Column(nullable = false)
  private String filename;

  @Column(nullable = false)
  private String email;

  @Column(nullable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private String s3OriginalKey;
}
