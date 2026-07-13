package com.example.demo.conf;

import com.example.demo.PojaGenerated;
import org.springframework.test.context.DynamicPropertyRegistry;

@PojaGenerated
public class BucketConf {

  void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("aws.s3.bucket", () -> "dummy-bucket");
    registry.add("aws.region", () -> "eu-west-3");
    registry.add("aws.ses.source", () -> "dummy-ses-source");
  }
}
