package org.pdfextractor.model;

import java.util.List;

public class ExtractionResult {
    private String extractedText;
    private List<String> imageTexts;
    private String outputFilePath;
    private boolean success;
    private String errorMessage;
    private int totalPages;
    private int imagesProcessed;


    public ExtractionResult() {}

    public ExtractionResult(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }


    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public List<String> getImageTexts() {
        return imageTexts;
    }

    public void setImageTexts(List<String> imageTexts) {
        this.imageTexts = imageTexts;
    }

    public String getOutputFilePath() {
        return outputFilePath;
    }

    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    public int getImagesProcessed() {
        return imagesProcessed;
    }

    public void setImagesProcessed(int imagesProcessed) {
        this.imagesProcessed = imagesProcessed;
    }
}
