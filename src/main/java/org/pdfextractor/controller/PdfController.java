package org.pdfextractor.controller;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.pdfextractor.model.ExtractionResult;
import org.pdfextractor.service.PdfTextExtractorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("")
public class PdfController {

    private static final Logger logger = LoggerFactory.getLogger(PdfController.class);

    @Autowired
    private PdfTextExtractorService pdfTextExtractorService;

    @GetMapping
    public String home() {
        return "index";
    }

    @GetMapping("/upload")
    public String uploadForm(Model model) {
        model.addAttribute("ocrAvailable", pdfTextExtractorService.isOCRAvailable());
        return "upload";
    }

    @PostMapping("/upload")
    public String handleFileUpload(@RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes,
                                   Model model) {

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a PDF file to upload.");
            return "redirect:/upload";
        }

        if (!isPdfFile(file)) {
            redirectAttributes.addFlashAttribute("error", "Please upload a valid PDF file.");
            return "redirect:/upload";
        }

        if (file.getSize() > 100 * 1024 * 1024) {
            redirectAttributes.addFlashAttribute("error", "File size must be less than 100MB.");
            return "redirect:/upload";
        }

        try {
            logger.info("Processing uploaded file: {}, size: {} bytes",
                    file.getOriginalFilename(), file.getSize());

            // Extract text from PDF
            ExtractionResult result = pdfTextExtractorService.extractTextFromPdf(file);

            if (result.isSuccess()) {
                model.addAttribute("result", result);
                model.addAttribute("filename", file.getOriginalFilename());
                redirectAttributes.addFlashAttribute("success",
                        String.format("Successfully extracted text from %d pages with %d images processed.",
                                result.getTotalPages(), result.getImagesProcessed()));
            } else {
                redirectAttributes.addFlashAttribute("error", result.getErrorMessage());
                return "redirect:/upload";
            }

        } catch (Exception e) {
            logger.error("Error processing file: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "An error occurred while processing the file: " + e.getMessage());
            return "redirect:/upload";
        }

        return "result";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadExtractedText(@RequestParam("file") String filePath) {
        try {
            File file = new File(filePath);

            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            byte[] content = Files.readAllBytes(Paths.get(filePath));
            String filename = file.getName();

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(content);

        } catch (IOException e) {
            logger.error("Error downloading file: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/api/extract")
    @ResponseBody
    public ResponseEntity<ExtractionResult> extractTextAPI(@RequestParam("file") MultipartFile file) {

        if (file.isEmpty() || !isPdfFile(file)) {
            ExtractionResult errorResult = new ExtractionResult(false, "Invalid PDF file");
            return ResponseEntity.badRequest().body(errorResult);
        }

        try {
            ExtractionResult result = pdfTextExtractorService.extractTextFromPdf(file);

            if (result.isSuccess()) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
            }

        } catch (Exception e) {
            logger.error("API error processing file: {}", e.getMessage(), e);
            ExtractionResult errorResult = new ExtractionResult(false, "Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResult);
        }
    }

    @GetMapping("/view")
    public String viewTextFile(@RequestParam("file") String filePath, Model model) {
        try {
            File file = new File(filePath);
            
            if (!file.exists()) {
                model.addAttribute("error", "File not found: " + filePath);
                return "view-text";
            }
            
            String content = Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
            model.addAttribute("content", content);
            model.addAttribute("filename", file.getName());
            model.addAttribute("fileSize", file.length());
            
            return "view-text";
            
        } catch (IOException e) {
            logger.error("Error reading file: {}", e.getMessage());
            model.addAttribute("error", "Error reading file: " + e.getMessage());
            return "view-text";
        }
    }

    @GetMapping("/api/health")
    @ResponseBody
    public ResponseEntity<String> healthCheck() {
        boolean ocrAvailable = pdfTextExtractorService.isOCRAvailable();
        String status = ocrAvailable ? "OCR available" : "OCR not configured";
        return ResponseEntity.ok("PDF Text Extractor is running. " + status);
    }

    private boolean isPdfFile(MultipartFile file) {
        String contentType = file.getContentType();
        String filename = file.getOriginalFilename();

        return (contentType != null && contentType.equals("application/pdf")) ||
                (filename != null && filename.toLowerCase().endsWith(".pdf"));
    }
}
