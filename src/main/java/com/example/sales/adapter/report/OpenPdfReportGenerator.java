package com.example.sales.adapter.report;

import com.example.sales.domain.ReportData;
import com.example.sales.domain.Sale;
import com.example.sales.port.ReportGenerator;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class OpenPdfReportGenerator implements ReportGenerator {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final OpenPdfFontProvider fonts;

    public OpenPdfReportGenerator(OpenPdfFontProvider fonts) {
        this.fonts = fonts;
    }

    @Override
    public byte[] generate(ReportData reportData) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 32, 32, 28, 32);
            PdfWriter writer = PdfWriter.getInstance(document, outputStream);
            document.open();

            addTitle(document, reportData);
            addSummary(document, reportData);
            addRegionChart(document, writer, reportData.summary().totalByRegion());
            addSalesTable(document, reportData);
            addBreakdownTable(document, "Підсумки по регіонах", "Регіон", reportData.summary().totalByRegion());
            addBreakdownTable(document, "Топ менеджерів", "Менеджер", reportData.summary().totalByManager());

            document.close();
            return outputStream.toByteArray();
        } catch (Exception error) {
            throw new ReportGenerationException("Не вдалося сформувати PDF-звіт", error);
        }
    }

    private void addTitle(Document document, ReportData reportData) throws DocumentException {
        Paragraph title = new Paragraph("Звіт про продажі", fonts.titleFont());
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);

        Paragraph period = new Paragraph(
                "Період: " + reportData.from().format(DATE_FORMAT) + " - " + reportData.to().format(DATE_FORMAT),
                fonts.normalFont()
        );
        period.setAlignment(Element.ALIGN_CENTER);
        document.add(period);

        Paragraph generatedAt = new Paragraph(
                "Сформовано: " + reportData.generatedAt().format(DATE_TIME_FORMAT),
                fonts.smallFont()
        );
        generatedAt.setAlignment(Element.ALIGN_CENTER);
        generatedAt.setSpacingAfter(16);
        document.add(generatedAt);
    }

    private void addSummary(Document document, ReportData reportData) throws DocumentException {
        Paragraph section = new Paragraph("Загальні підсумки", fonts.sectionFont());
        section.setSpacingBefore(4);
        section.setSpacingAfter(8);
        document.add(section);

        PdfPTable table = new PdfPTable(new float[]{3, 2, 2});
        table.setWidthPercentage(100);
        table.addCell(headerCell("Кількість продажів"));
        table.addCell(headerCell("Загальна сума"));
        table.addCell(headerCell("Кількість регіонів"));
        table.addCell(bodyCell(String.valueOf(reportData.sales().size())));
        table.addCell(bodyCell(money(reportData.summary().totalAmount())));
        table.addCell(bodyCell(String.valueOf(reportData.summary().totalByRegion().size())));
        table.setSpacingAfter(14);
        document.add(table);
    }

    private void addRegionChart(Document document, PdfWriter writer, Map<String, BigDecimal> totalsByRegion) throws DocumentException {
        Paragraph section = new Paragraph("Діаграма продажів по регіонах", fonts.sectionFont());
        section.setSpacingBefore(4);
        section.setSpacingAfter(8);
        document.add(section);

        if (totalsByRegion.isEmpty()) {
            Paragraph empty = new Paragraph("Немає даних для побудови діаграми.", fonts.normalFont());
            empty.setSpacingAfter(14);
            document.add(empty);
            return;
        }

        float width = 720f;
        float height = 170f;
        PdfContentByte contentByte = writer.getDirectContent();
        PdfTemplate template = contentByte.createTemplate(width, height);

        float left = 55f;
        float bottom = 32f;
        float chartWidth = width - 80f;
        float chartHeight = height - 62f;

        template.setColorStroke(new Color(80, 80, 80));
        template.rectangle(left, bottom, chartWidth, chartHeight);
        template.stroke();

        BigDecimal max = totalsByRegion.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        int count = totalsByRegion.size();
        float step = chartWidth / Math.max(1, count);
        float barWidth = Math.max(24f, step * 0.55f);
        int index = 0;

        for (Map.Entry<String, BigDecimal> entry : totalsByRegion.entrySet()) {
            BigDecimal value = entry.getValue();
            float ratio = value.divide(max, 4, RoundingMode.HALF_UP).floatValue();
            float barHeight = Math.max(4f, chartHeight * ratio);
            float x = left + index * step + (step - barWidth) / 2f;

            template.setColorFill(new Color(37, 99, 235));
            template.rectangle(x, bottom, barWidth, barHeight);
            template.fill();

            template.beginText();
            template.setFontAndSize(fonts.baseFont(), 8);
            template.setColorFill(Color.BLACK);
            template.showTextAligned(Element.ALIGN_CENTER, shortText(entry.getKey(), 16), x + barWidth / 2f, 13f, 0);
            template.showTextAligned(Element.ALIGN_CENTER, money(value), x + barWidth / 2f, bottom + barHeight + 6f, 0);
            template.endText();
            index++;
        }

        Image image = Image.getInstance(template);
        image.setAlignment(Element.ALIGN_CENTER);
        image.setSpacingAfter(14);
        document.add(image);
    }

    private void addSalesTable(Document document, ReportData reportData) throws DocumentException {
        Paragraph section = new Paragraph("Таблиця продажів", fonts.sectionFont());
        section.setSpacingBefore(6);
        section.setSpacingAfter(8);
        document.add(section);

        if (reportData.sales().isEmpty()) {
            Paragraph empty = new Paragraph("За обраний період продажів немає.", fonts.normalFont());
            empty.setSpacingAfter(14);
            document.add(empty);
            return;
        }

        PdfPTable table = new PdfPTable(new float[]{0.7f, 2.4f, 2.4f, 1.4f, 1.4f, 1.8f});
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        table.addCell(headerCell("ID"));
        table.addCell(headerCell("Менеджер"));
        table.addCell(headerCell("Товар"));
        table.addCell(headerCell("Сума"));
        table.addCell(headerCell("Дата"));
        table.addCell(headerCell("Регіон"));

        for (Sale sale : reportData.sales()) {
            table.addCell(bodyCell(String.valueOf(sale.id())));
            table.addCell(bodyCell(sale.manager()));
            table.addCell(bodyCell(sale.product()));
            table.addCell(bodyCell(money(sale.amount())));
            table.addCell(bodyCell(sale.date().format(DATE_FORMAT)));
            table.addCell(bodyCell(sale.region()));
        }

        table.setSpacingAfter(14);
        document.add(table);
    }

    private void addBreakdownTable(Document document, String title, String firstColumn, Map<String, BigDecimal> values) throws DocumentException {
        Paragraph section = new Paragraph(title, fonts.sectionFont());
        section.setSpacingBefore(6);
        section.setSpacingAfter(8);
        document.add(section);

        if (values.isEmpty()) {
            Paragraph empty = new Paragraph("Немає даних.", fonts.normalFont());
            empty.setSpacingAfter(12);
            document.add(empty);
            return;
        }

        PdfPTable table = new PdfPTable(new float[]{3, 2});
        table.setWidthPercentage(65);
        table.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(headerCell(firstColumn));
        table.addCell(headerCell("Сума"));

        values.forEach((key, value) -> {
            table.addCell(bodyCell(key));
            table.addCell(bodyCell(money(value)));
        });
        table.setSpacingAfter(12);
        document.add(table);
    }

    private PdfPCell headerCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, fonts.headerFont()));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(new Color(229, 231, 235));
        cell.setPadding(6);
        cell.setBorder(Rectangle.BOX);
        return cell;
    }

    private PdfPCell bodyCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, fonts.normalFont()));
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        return cell;
    }

    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString() + " грн";
    }

    private String shortText(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength - 1) + "…";
    }
}
