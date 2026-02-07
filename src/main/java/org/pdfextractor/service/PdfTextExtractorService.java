package org.pdfextractor.service;

import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.text.PDFTextStripper;
import org.pdfextractor.model.ExtractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PdfTextExtractorService {

    private static final Logger logger = LoggerFactory.getLogger(PdfTextExtractorService.class);

    @Autowired
    private OCRService ocrService;

    private final String uploadDir = "uploads";
    private final String outputDir = "uploads/output";

    public PdfTextExtractorService() {
        createDirectoriesIfNotExist();
    }

    public ExtractionResult extractTextFromPdf(MultipartFile file) {
        ExtractionResult result = new ExtractionResult();

        try {
            Path tempFile = saveUploadedFile(file);
            result = extractTextFromPdfFile(tempFile.toFile());
            if (result.isSuccess()) {
                String outputPath = saveTextToFile(result.getExtractedText(), file.getOriginalFilename());
                result.setOutputFilePath(outputPath);
            }
            Files.deleteIfExists(tempFile);

        } catch (Exception e) {
            logger.error("Error extracting text from PDF: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setErrorMessage("Failed to process PDF: " + e.getMessage());
        }

        return result;
    }

    private ExtractionResult extractTextFromPdfFile(File pdfFile) {
        ExtractionResult result = new ExtractionResult();
        StringBuilder allText = new StringBuilder();
        List<String> imageTexts = new ArrayList<>();

        PDDocument document = null;
        try {
            document = PDDocument.load(pdfFile);
            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setSortByPosition(true); // Better text ordering
            String directText = textStripper.getText(document);

            allText.append("=== DIRECT TEXT FROM PDF ===\n");
            allText.append(directText).append("\n\n");

            allText.append("=== TEXT FROM IMAGES (OCR) ===\n");
            int imageCount = 0;

            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                PDPage page = document.getPage(pageIndex);
                imageCount += extractImagesFromPage(page, imageTexts, pageIndex + 1);
            }

            for (int i = 0; i < imageTexts.size(); i++) {
                allText.append(String.format("--- Image %d ---\n", i + 1));
                allText.append(imageTexts.get(i)).append("\n\n");
            }

            result.setExtractedText(allText.toString());
            result.setImageTexts(imageTexts);
            result.setTotalPages(document.getNumberOfPages());
            result.setImagesProcessed(imageCount);
            result.setSuccess(true);

            logger.info("Successfully extracted text from PDF. Pages: {}, Images: {}",
                    document.getNumberOfPages(), imageCount);

        } catch (Exception e) {
            logger.error("Error processing PDF file: {}", e.getMessage(), e);
            result.setSuccess(false);
            result.setErrorMessage("Failed to extract text: " + e.getMessage());
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    logger.warn("Error closing PDF document: {}", e.getMessage());
                }
            }
        }

        return result;
    }

    private int extractImagesFromPage(PDPage page, List<String> imageTexts, int pageNumber) {
        int imageCount = 0;

        try {
            PDResources resources = page.getResources();

            if (resources != null) {
                Iterable<COSName> xObjectNames = resources.getXObjectNames();

                for (COSName name : xObjectNames) {
                    PDXObject xobject = resources.getXObject(name);

                    if (xobject instanceof PDImageXObject) {
                        PDImageXObject image = (PDImageXObject) xobject;
                        imageCount++;

                        try {
                            BufferedImage bufferedImage = image.getImage();

                            if (bufferedImage != null) {
                                String ocrText = ocrService.extractTextFromImage(bufferedImage);

                                if (ocrText != null && !ocrText.trim().isEmpty()) {
                                    String formattedText = String.format("Page %d, Image %d:\n%s",
                                            pageNumber, imageCount, ocrText.trim());
                                    imageTexts.add(formattedText);
                                    logger.info("OCR extracted {} characters from page {} image {}",
                                            ocrText.length(), pageNumber, imageCount);
                                }
                            } else {
                                logger.warn("Could not get BufferedImage from PDImageXObject on page {}", pageNumber);
                            }
                        } catch (Exception e) {
                            logger.error("Error processing image {} on page {}: {}", imageCount, pageNumber, e.getMessage());
                        }

                    } else if (xobject instanceof PDFormXObject) {
                        imageCount += extractImagesFromForm((PDFormXObject) xobject, imageTexts, pageNumber);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Error extracting images from page {}: {}", pageNumber, e.getMessage());
        }

        return imageCount;
    }

    private int extractImagesFromForm(PDFormXObject form, List<String> imageTexts, int pageNumber) {
        int imageCount = 0;

        try {
            PDResources resources = form.getResources();

            if (resources != null) {
                Iterable<COSName> xObjectNames = resources.getXObjectNames();

                for (COSName name : xObjectNames) {
                    PDXObject xobject = resources.getXObject(name);

                    if (xobject instanceof PDImageXObject) {
                        PDImageXObject image = (PDImageXObject) xobject;
                        imageCount++;

                        try {
                            BufferedImage bufferedImage = image.getImage();

                            if (bufferedImage != null) {
                                String ocrText = ocrService.extractTextFromImage(bufferedImage);

                                if (ocrText != null && !ocrText.trim().isEmpty()) {
                                    String formattedText = String.format("Page %d, Form Image %d:\n%s",
                                            pageNumber, imageCount, ocrText.trim());
                                    imageTexts.add(formattedText);
                                }
                            }
                        } catch (Exception e) {
                            logger.error("Error processing form image {} on page {}: {}", imageCount, pageNumber, e.getMessage());
                        }

                    } else if (xobject instanceof PDFormXObject) {
                        imageCount += extractImagesFromForm((PDFormXObject) xobject, imageTexts, pageNumber);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("Error extracting images from form: {}", e.getMessage());
        }

        return imageCount;
    }

    private Path saveUploadedFile(MultipartFile file) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = timestamp + "_" + file.getOriginalFilename();
        Path tempFile = Paths.get(uploadDir, filename);

        Files.copy(file.getInputStream(), tempFile);
        logger.info("Saved uploaded file: {}", tempFile);

        return tempFile;
    }


    private String saveTextToFile(String text, String originalFilename) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String baseFilename = originalFilename.replaceAll("\\.[^.]*$", ""); // Remove extension
        String outputFilename = timestamp + "_" + baseFilename + "_extracted.txt";
        Path outputPath = Paths.get(outputDir, outputFilename);

        Files.write(outputPath, text.getBytes(StandardCharsets.UTF_8));

        logger.info("Saved extracted text to: {}", outputPath);
        return outputPath.toString();
    }

    private void createDirectoriesIfNotExist() {
        try {
            Files.createDirectories(Paths.get(uploadDir));
            Files.createDirectories(Paths.get(outputDir));
        } catch (IOException e) {
            logger.error("Failed to create directories: {}", e.getMessage());
        }
    }

    public boolean isOCRAvailable() {
        return ocrService.isOCRConfigured();
    }
}
