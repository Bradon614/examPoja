package com.example.demo.repository;

import com.example.demo.PojaGenerated;
import java.util.UUID;

import com.example.demo.image.ImageSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

@PojaGenerated
public interface ImageSubmissionRepository extends JpaRepository<ImageSubmission, UUID> {}
