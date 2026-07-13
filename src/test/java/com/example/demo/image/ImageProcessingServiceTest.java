package com.example.demo.image;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

import com.example.demo.service.ImageProcessingService;
import org.junit.jupiter.api.Test;

class ImageProcessingServiceTest {

  private final ImageProcessingService service = new ImageProcessingService();

  @Test
  void converts_image_to_black_and_white() throws IOException {
    var pngBytes = createSamplePng();

    var result = service.toBlackAndWhite(pngBytes);

    assertNotNull(result);
    assertTrue(result.length > 0);
  }

  @Test
  void rejects_invalid_image_bytes() {
    assertThrows(IllegalArgumentException.class, () -> service.toBlackAndWhite(new byte[] {1, 2, 3}));
  }

  private byte[] createSamplePng() throws IOException {
    var image = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
    var graphics = image.createGraphics();
    graphics.setColor(Color.RED);
    graphics.fillRect(0, 0, 10, 10);
    graphics.dispose();

    var outputStream = new ByteArrayOutputStream();
    ImageIO.write(image, "png", outputStream);
    return outputStream.toByteArray();
  }
}
