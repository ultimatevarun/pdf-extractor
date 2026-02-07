# PDF Extractor

A Spring Boot application for extracting text from PDFs, including OCR support for Hindi and English using Tesseract.

## Tesseract OCR Setup

### macOS

1. Install Tesseract and language packs via Homebrew:
   ```bash
   brew install tesseract
   brew install tesseract-lang
   ```

2. Verify installation:
   ```bash
   tesseract --version
   ```

3. Run the application with the correct environment variable:
   ```bash
   TESSDATA_PREFIX=/opt/homebrew/share/tessdata ./mvnw spring-boot:run
   ```

   Or set it permanently in your shell profile (`~/.zshrc` or `~/.bash_profile`):
   ```bash
   export TESSDATA_PREFIX=/opt/homebrew/share/tessdata
   ```

### Linux (Ubuntu/Debian)

1. Install Tesseract and language packs:
   ```bash
   sudo apt update
   sudo apt install tesseract-ocr tesseract-ocr-eng tesseract-ocr-hin
   ```

2. Verify installation:
   ```bash
   tesseract --version
   ```

3. Run the application:
   ```bash
   TESSDATA_PREFIX=/usr/share/tesseract-ocr/4.00/tessdata ./mvnw spring-boot:run
   ```

   Or set it permanently in `~/.bashrc`:
   ```bash
   export TESSDATA_PREFIX=/usr/share/tesseract-ocr/4.00/tessdata
   ```

### Linux (Fedora/RHEL/CentOS)

1. Install Tesseract and language packs:
   ```bash
   sudo dnf install tesseract tesseract-langpack-eng tesseract-langpack-hin
   ```

2. Run the application:
   ```bash
   TESSDATA_PREFIX=/usr/share/tesseract/tessdata ./mvnw spring-boot:run
   ```

## Troubleshooting

### "Failed loading language" error
Ensure `TESSDATA_PREFIX` points to the directory containing `.traineddata` files, not the tesseract binary.

Check available languages:
```bash
ls $TESSDATA_PREFIX/*.traineddata
```

### SIGSEGV crash
This usually indicates a version mismatch between Tess4J and the system Tesseract library. The application uses Tess4J 5.14.0 which is compatible with Tesseract 5.5.x.

## Reference Documentation

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/3.5.5/maven-plugin)
* [Tesseract OCR](https://github.com/tesseract-ocr/tesseract)
* [Tess4J](https://github.com/nguyenq/tess4j)

