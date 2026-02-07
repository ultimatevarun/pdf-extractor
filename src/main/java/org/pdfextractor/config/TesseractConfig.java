package org.pdfextractor.config;

import net.sourceforge.tess4j.Tesseract;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class TesseractConfig {

    @Value("${tesseract.data.path:./tessdata}")
    private String tesseractDataPath;

    @Bean
    public Tesseract tesseract() {
        Tesseract tesseract = new Tesseract();

        File tessDataDir = new File(tesseractDataPath);
        if (tessDataDir.exists()) {
            tesseract.setDatapath(tesseractDataPath);
        } else {
            tesseract.setDatapath("/opt/homebrew/share/tessdata");
        }

        tesseract.setLanguage("eng+hin");
        tesseract.setOcrEngineMode(3);
        tesseract.setPageSegMode(3);
        return tesseract;
    }
}
