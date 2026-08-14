package com.example.sales.adapter.report;

import com.example.sales.config.ReportProperties;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.BaseFont;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Component
public class OpenPdfFontProvider {
    private final ReportProperties properties;
    private final ResourceLoader resourceLoader;
    private BaseFont cachedBaseFont;

    public OpenPdfFontProvider(ReportProperties properties, ResourceLoader resourceLoader) {
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    public synchronized BaseFont baseFont() {
        if (cachedBaseFont == null) {
            cachedBaseFont = loadBaseFont();
        }
        return cachedBaseFont;
    }

    public Font titleFont() {
        return new Font(baseFont(), 18, Font.BOLD);
    }

    public Font sectionFont() {
        return new Font(baseFont(), 14, Font.BOLD);
    }

    public Font headerFont() {
        return new Font(baseFont(), 10, Font.BOLD);
    }

    public Font normalFont() {
        return new Font(baseFont(), 10, Font.NORMAL);
    }

    public Font smallFont() {
        return new Font(baseFont(), 8, Font.NORMAL);
    }

    private BaseFont loadBaseFont() {
        try {
            if (StringUtils.hasText(properties.getFontPath())) {
                Path configuredPath = Path.of(properties.getFontPath());
                if (Files.exists(configuredPath)) {
                    return createBaseFont(configuredPath);
                }
            }

            BaseFont classpathFont = tryClasspathFont("classpath:fonts/DejaVuSans.ttf");
            if (classpathFont != null) {
                return classpathFont;
            }

            classpathFont = tryClasspathFont("classpath:fonts/LiberationSans-Regular.ttf");
            if (classpathFont != null) {
                return classpathFont;
            }

            for (String path : systemFontCandidates()) {
                Path candidate = Path.of(path);
                if (Files.exists(candidate)) {
                    return createBaseFont(candidate);
                }
            }

            throw new ReportGenerationException("Не знайдено TTF-шрифт для кирилиці. Додайте DejaVuSans.ttf у src/main/resources/fonts або задайте REPORT_FONT_PATH.");
        } catch (IOException | DocumentException error) {
            throw new ReportGenerationException("Помилка під час завантаження TTF-шрифту", error);
        }
    }

    private BaseFont tryClasspathFont(String location) throws IOException, DocumentException {
        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            return null;
        }

        Path tempFile = Files.createTempFile("sales-report-font-", ".ttf");
        try (InputStream inputStream = resource.getInputStream()) {
            Files.copy(inputStream, tempFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        tempFile.toFile().deleteOnExit();
        return createBaseFont(tempFile);
    }

    private BaseFont createBaseFont(Path fontPath) throws IOException, DocumentException {
        return BaseFont.createFont(fontPath.toAbsolutePath().toString(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
    }

    private List<String> systemFontCandidates() {
        return List.of(
                "C:/Windows/Fonts/arial.ttf",
                "C:/Windows/Fonts/calibri.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf",
                "/System/Library/Fonts/Supplemental/Arial Unicode.ttf",
                "/System/Library/Fonts/Supplemental/Arial.ttf"
        );
    }
}
