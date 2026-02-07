package org.pdfextractor.service;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;

@Service
public class OCRService {

    private static final Logger logger = LoggerFactory.getLogger(OCRService.class);

    @Autowired
    private Tesseract tesseract;

    public String extractTextFromImage(BufferedImage image) {
        try {
            String result = tesseract.doOCR(image);
            logger.info("OCR extraction successful. Text length: {}", result.length());
            return result;
        } catch (TesseractException e) {
            logger.error("OCR failed for BufferedImage: {}", e.getMessage());
            return "";
        }
    }

    public String extractTextFromImageFile(File imageFile) {
        try {
            String result = tesseract.doOCR(imageFile);
            logger.info("OCR extraction successful for file: {}. Text length: {}",
                    imageFile.getName(), result.length());
            return result;
        } catch (TesseractException e) {
            logger.error("OCR failed for file {}: {}", imageFile.getName(), e.getMessage());
            return "";
        }
    }

    public boolean isOCRConfigured() {
        try {
            BufferedImage testImage = new BufferedImage(100, 50, BufferedImage.TYPE_INT_RGB);
            tesseract.doOCR(testImage);
            return true;
        } catch (Exception e) {
            logger.error("OCR configuration test failed: {}", e.getMessage());
            return false;
        }
    }
}
