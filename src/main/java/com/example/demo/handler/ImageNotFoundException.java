package com.example.demo.handler;

import com.example.demo.PojaGenerated;

@PojaGenerated
public class ImageNotFoundException extends RuntimeException {

  public ImageNotFoundException(String message) {
    super(message);
  }
}
