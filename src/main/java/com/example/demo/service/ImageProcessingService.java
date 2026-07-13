package com.example.demo.service;

import com.example.demo.PojaGenerated;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Service;

@PojaGenerated
@Service
public class ImageProcessingService {

  private static final String OUTPUT_FORMAT = "png";

  public byte[] toBlackAndWhite(byte[] imageBytes) throws IOException {
    var original = ImageIO.read(new ByteArrayInputStream(imageBytes));
    if (original == null) {
      throw new IllegalArgumentException("Fichier image invalide");
    }

    var grayscale =
        new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    var graphics = grayscale.createGraphics();
    graphics.drawImage(original, 0, 0, null);
    graphics.dispose();

    var outputStream = new ByteArrayOutputStream();
    ImageIO.write(grayscale, OUTPUT_FORMAT, outputStream);
    return outputStream.toByteArray();
  }

  public String blackAndWhiteContentType() {
    return "image/png";
  }
}
