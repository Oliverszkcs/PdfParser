package org.example.pdfparserdocling.Controllers;

import org.example.pdfparserdocling.Helpers.PdfToImageConverter;
import org.example.pdfparserdocling.Services.OllamaClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.*;

@RestController
@RequestMapping("/ollama")
public class OllamaController {

    private final OllamaClient ollamaClient;

    public OllamaController(OllamaClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    @PostMapping("/test")
    public ResponseEntity<String> test(@RequestParam MultipartFile file) {
        try {


            List<String> base64Images = new ArrayList<>();

            if (file.getContentType().equals("application/pdf")) {

                List<BufferedImage> images =
                        PdfToImageConverter.convertPdfToImages(file.getInputStream());

                for (BufferedImage img : images) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(img, "png", baos);
                    base64Images.add(
                            Base64.getEncoder().encodeToString(baos.toByteArray())
                    );
                }

            } else {
                base64Images.add(
                        Base64.getEncoder().encodeToString(file.getBytes())
                );
            }

            Map<String, Object> body = new HashMap<>();
            body.put("model", "deepseek-ocr");
            body.put("prompt", "Extract all text from the image and convert it to HTML precisely:");
            body.put("stream", false);
            body.put("images", base64Images);

            String response = ollamaClient.generate(body).block();
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
}
